package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCostRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.shared.model.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedger;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedgerRepository;
import com.motiveschina.erp.domain.financial.profit.ShipmentProfitLedger;
import com.motiveschina.erp.domain.financial.profit.ShipmentProfitLedgerRepository;
import com.motiveschina.erp.domain.financial.profit.ShipmentProfitLedgerType;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.shared.model.BusinessMode;
import com.motiveschina.erp.domain.shared.model.CounterpartyType;
import com.motiveschina.erp.domain.shared.model.OwnerType;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 利润账管理器
 * <p>
 * 负责：利润账生成与撤销
 * </p>
 *
 * <h3>利润账生成规则</h3>
 *
 * <h4>成衣出口利润账（A段）</h4>
 * <ul>
 *   <li>公式：A段利润 = 成衣出口单价 × 出口数量 − 所有国内成本</li>
 *   <li>场景：成本单生效时生成</li>
 *   <li>规则：归属主体为 DeliveryRequest.seller（国内主体）</li>
 *   <li>规则：交易对手为 DeliveryRequest.buyer（海外主体）</li>
 * </ul>
 *
 * <h4>成衣销售利润账（B段）</h4>
 * <ul>
 *   <li>公式：B段利润 = 成衣出运单价 × 出运数量 − 国外主体所有成本</li>
 *   <li>场景：成本单生效时生成</li>
 *   <li>规则：归属主体为 DeliveryRequest.buyer（海外主体）</li>
 *   <li>规则：交易对手为 BulkShipment.customer</li>
 * </ul>
 *
 * <h4>集团成衣毛利账</h4>
 * <ul>
 *   <li>公式：集团毛利 = 成衣出运单价 × 出运数量 − 所有成本</li>
 *   <li>场景：成本单生效时生成</li>
 *   <li>规则：归属主体和交易对手为空</li>
 * </ul>
 *
 * <h4>物料出口利润账</h4>
 * <ul>
 *   <li>公式：物料出口利润 = 出口物料报关总价 − 本次走货消耗物料成本</li>
 *   <li>场景：成本单生效时生成（物料跟随成衣）</li>
 *   <li>规则：不归属成衣出货单（shipment=null）</li>
 *   <li>规则：通过 materialShipmentId 关联物料出货单</li>
 *   <li>规则：成本来源为 BulkMaterialCost.consumeAmountUsd</li>
 * </ul>
 *
 * <h3>触发时机</h3>
 * <ul>
 *   <li>成本单提交 → BulkShipmentCostService.submit()</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class ProfitManager {

    private final ShipmentProfitLedgerRepository profitLedgerRepository;
    private final ShipmentCostLedgerRepository costLedgerRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final BulkMaterialCostRepository bulkMaterialCostRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;

    /**
     * 生效利润账（成衣 + 物料）
     * <p>
     * 场景：成本单提交生效时，统一生成成衣利润账和物料利润账
     * <br>
     * 规则：遍历出货单 → 生成成衣利润账 → 生成物料利润账
     * <br>
     * 规则：入账前校验 canProfit()，防止重复入账
     * <br>
     * 规则：入账后标记 isProfitLedgered = true
     * </p>
     */
    public void generateProfitLedgers(List<BulkShipment> shipments) {
        AssertionUtils.must(shipments != null && !shipments.isEmpty(), "出货单不能为空");

        List<ShipmentProfitLedger> ledgers = new ArrayList<>();
        for (var shipment : shipments) {
            // 规则：入账前校验 canProfit()，防止重复入账
            AssertionUtils.must(shipment.canProfit(), "成衣已入利润账，不能重复入账");

            // 规则：生成成衣利润账
            ledgers.addAll(generateBulkProfitLedgers(shipment));

            // 规则：生成物料利润账（跟随成衣）
            generateMaterialProfitLedgers(shipment);

            // 规则：入账后标记 isProfitLedgered = true
            shipment.markProfitLedgered();
            bulkShipmentRepository.save(shipment);
        }

        profitLedgerRepository.saveAll(ledgers);
    }

    /**
     * 撤销利润账（成衣 + 物料）
     * <p>
     * 场景：成本单撤销时，统一删除成衣利润账和物料利润账
     * <br>
     * 规则：删除成衣利润账 → 删除物料利润账 → 还原状态
     * </p>
     */
    public void revokeProfitLedgers(BulkShipment shipment) {
        AssertionUtils.must(shipment != null, "出货单不能为空");
        AssertionUtils.must(
            Boolean.TRUE.equals(shipment.getIsProfitLedgered()),
            "状态不一致，预期已入账"
        );

        // 规则：删除成衣利润账
        profitLedgerRepository.deleteByShipmentId(shipment.getId());

        // 规则：删除物料利润账（本次走货关联的物料批次）
        var materialCosts = bulkMaterialCostRepository.findByBulkShipmentIdIn(List.of(shipment.getId()));
        if (materialCosts != null && !materialCosts.isEmpty()) {
            for (var mc : materialCosts) {
                var receiptItem = mc.getReceiptItem();
                if (receiptItem == null) continue;

                var materialShipment = findMaterialShipment(receiptItem);
                if (materialShipment == null) continue;

                if (Boolean.TRUE.equals(materialShipment.getIsProfitLedgered())) {
                    profitLedgerRepository.deleteByMaterialShipmentId(materialShipment.getId());
                    materialShipment.clearProfitLedgered();
                    materialShipmentRepository.save(materialShipment);
                }
            }
        }

        // 规则：还原成衣状态
        shipment.clearProfitLedgered();
        bulkShipmentRepository.save(shipment);
    }

    /**
     * 生成成衣利润账
     * <p>
     * 场景：根据成本账汇总计算三段利润账
     * <br>
     * 规则：生成 BULK_EXPORT + BULK_SALES + BULK_MARGIN 三种利润账
     * <br>
     * 规则：成本数据从 ShipmentCostLedgerRepository 查询
     * </p>
     */
    private List<ShipmentProfitLedger> generateBulkProfitLedgers(BulkShipment shipment) {
        List<ShipmentProfitLedger> ledgers = new ArrayList<>();

        // 规则：从出运委托获取业务参数
        var deliveryRequest = findDeliveryRequest(shipment);
        if (deliveryRequest == null) return ledgers;

        var businessMode = deliveryRequest.getBusinessMode();
        var seller = deliveryRequest.getSeller();
        var buyer = deliveryRequest.getBuyer();
        var customer = shipment.getCustomer();

        // 规则：OTHER 模式不生成利润账
        if (businessMode == BusinessMode.OTHER) return ledgers;

        // 规则：必须有 seller 才生成利润账
        if (seller == null) return ledgers;

        var profitDate = shipment.getShipDate();
        var quantity = shipment.getShipQuantity() != null ? shipment.getShipQuantity() : 0;

        // 规则：从 Repository 读取成本账
        var costLedgers = costLedgerRepository.findByShipmentId(shipment.getId());

        // 公式：国内成本 = Σ(costLedgers WHERE isOverseas=false)
        var domesticCostUsd = sumDomesticCosts(costLedgers);

        // 公式：国外成本 = Σ(costLedgers WHERE isOverseas=true)
        var overseasCostUsd = sumOverseasCosts(costLedgers);

        // 公式：全部成本 = Σ(costLedgers)
        var allCostUsd = sumAllCosts(costLedgers);

        // 规则：生成 A段利润账（EXPORT）
        if (businessMode == BusinessMode.OVERSEAS_SHIPMENT && buyer != null) {
            var exportLedger = buildBulkExportLedger(shipment, seller, buyer, businessMode, profitDate, quantity, domesticCostUsd);
            if (exportLedger != null) {
                ledgers.add(exportLedger);
            }
        }

        // 规则：生成 B段利润账（SALES）
        if (customer != null) {
            var owner = businessMode == BusinessMode.OVERSEAS_SHIPMENT ? buyer : seller;
            if (owner != null) {
                var salesLedger = buildBulkSalesLedger(shipment, owner, customer, businessMode, profitDate, quantity, overseasCostUsd);
                if (salesLedger != null) {
                    ledgers.add(salesLedger);
                }
            }
        }

        // 规则：生成集团毛利账（MARGIN）
        var marginLedger = buildBulkMarginLedger(shipment, businessMode, profitDate, quantity, allCostUsd);
        if (marginLedger != null) {
            ledgers.add(marginLedger);
        }

        return ledgers;
    }

    /**
     * 生成物料跟随成衣利润账
     * <p>
     * 场景：成本单生效时，检查物料是否跟随成衣出口
     * <br>
     * 规则：从 BulkMaterialCost 获取 MaterialShipment
     * <br>
     * 规则：检查 MaterialShipment 是否已入利润账
     * <br>
     * 规则：只有 DOMESTIC_PURCHASE_EXPORT 才生成利润账
     * <br>
     * 公式：物料出口利润 = 出口物料报关总价 − 本次走货消耗物料成本
     * <br>
     * 规则：不归属成衣出货单（shipment=null）
     * </p>
     */
    private void generateMaterialProfitLedgers(BulkShipment shipment) {
        // 规则：获取本次走货关联的物料批次
        var materialCosts = bulkMaterialCostRepository.findByBulkShipmentIdIn(List.of(shipment.getId()));
        if (materialCosts == null || materialCosts.isEmpty()) return;

        for (var mc : materialCosts) {
            var receiptItem = mc.getReceiptItem();
            if (receiptItem == null) continue;

            // 规则：找到物料出运记录
            var materialShipment = findMaterialShipment(receiptItem);
            if (materialShipment == null) continue;

            // 规则：检查是否已入账
            if (!materialShipment.canProfit()) continue;

            // 规则：检查业务模式（只有 DOMESTIC_PURCHASE_EXPORT 才生成）
            var deliveryRequest = findDeliveryRequestByMaterialShipment(materialShipment);
            if (deliveryRequest == null || deliveryRequest.getBusinessMode() != BusinessMode.DOMESTIC_PURCHASE_EXPORT) continue;

            // 规则：生成物料利润账
            var ledger = buildMaterialProfitLedger(materialShipment, receiptItem, deliveryRequest, shipment.getShipDate());
            if (ledger != null) {
                profitLedgerRepository.save(ledger);
                materialShipment.markProfitLedgered();
                materialShipmentRepository.save(materialShipment);
            }
        }
    }

    /**
     * 构建 A段利润账（EXPORT）
     * <p>
     * 场景：国内主体卖给海外主体
     * <br>
     * 公式：A段利润 = 成衣出口单价 × 出口数量 − 所有国内成本
     * </p>
     */
    private ShipmentProfitLedger buildBulkExportLedger(BulkShipment shipment, Company seller, Company buyer, BusinessMode businessMode, LocalDate profitDate, Integer quantity, BigDecimal domesticCostUsd) {
        if (seller == null || buyer == null) return null;

        // 公式：收入 = 成衣出口单价 × 出口数量
        var customsUnitPrice = shipment.getCustomsUnitPrice();
        if (customsUnitPrice == null || NumberUtil.isLessOrEqual(customsUnitPrice, BigDecimal.ZERO)) return null;

        var incomeUsd = customsUnitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(shipment);
        ledger.setBusinessMode(businessMode);
        ledger.setOwnerCompany(seller);
        ledger.setOwnerType(OwnerType.COMPANY);
        ledger.setOwnerName(seller.getShortName() != null ? seller.getShortName() : seller.getName());
        ledger.setCounterpartyCompany(buyer);
        ledger.setCounterpartyType(CounterpartyType.COMPANY);
        ledger.setCounterpartyName(buyer.getShortName() != null ? buyer.getShortName() : buyer.getName());
        ledger.setProfitType(ShipmentProfitLedgerType.BULK_EXPORT);
        ledger.setGoodType(DeliveryGoodType.BULK);
        ledger.setIncomeUsd(incomeUsd);
        ledger.setCostUsd(domesticCostUsd);
        ledger.setProfitDate(profitDate);
        ledger.setQuantity(quantity);
        ledger.calculateProfit();

        return ledger;
    }

    /**
     * 构建 B段利润账（SALES）
     * <p>
     * 场景：海外主体卖给客户
     * <br>
     * 公式：B段利润 = 成衣出运单价 × 出运数量 − 国外主体所有成本
     * </p>
     */
    private ShipmentProfitLedger buildBulkSalesLedger(BulkShipment shipment, Company owner, Customer customer, BusinessMode businessMode, LocalDate profitDate, Integer quantity, BigDecimal overseasCostUsd) {
        if (owner == null || customer == null) return null;

        // 公式：收入 = 成衣出运单价 × 出运数量
        var shippingUnitPrice = shipment.getShippingUnitPrice();
        if (shippingUnitPrice == null || NumberUtil.isLessOrEqual(shippingUnitPrice, BigDecimal.ZERO)) return null;

        var incomeUsd = shippingUnitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(shipment);
        ledger.setBusinessMode(businessMode);
        ledger.setOwnerCompany(owner);
        ledger.setOwnerType(OwnerType.COMPANY);
        ledger.setOwnerName(owner.getShortName() != null ? owner.getShortName() : owner.getName());
        ledger.setCounterpartyCustomer(customer);
        ledger.setCounterpartyType(CounterpartyType.CUSTOMER);
        ledger.setCounterpartyName(customer.getName());
        ledger.setProfitType(ShipmentProfitLedgerType.BULK_SALES);
        ledger.setGoodType(DeliveryGoodType.BULK);
        ledger.setIncomeUsd(incomeUsd);
        ledger.setCostUsd(overseasCostUsd);
        ledger.setProfitDate(profitDate);
        ledger.setQuantity(quantity);
        ledger.calculateProfit();

        return ledger;
    }

    /**
     * 构建集团毛利账（MARGIN）
     * <p>
     * 场景：集团整体毛利
     * <br>
     * 公式：集团毛利 = 成衣出运单价 × 出运数量 − 所有成本
     * <br>
     * 规则：归属主体和交易对手为空
     * </p>
     */
    private ShipmentProfitLedger buildBulkMarginLedger(BulkShipment shipment, BusinessMode businessMode, LocalDate profitDate, Integer quantity, BigDecimal allCostUsd) {
        // 公式：收入 = 成衣出运单价 × 出运数量
        var shippingUnitPrice = shipment.getShippingUnitPrice();
        if (shippingUnitPrice == null || NumberUtil.isLessOrEqual(shippingUnitPrice, BigDecimal.ZERO)) return null;

        var incomeUsd = shippingUnitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(shipment);
        ledger.setBusinessMode(businessMode);
        ledger.setProfitType(ShipmentProfitLedgerType.BULK_MARGIN);
        ledger.setGoodType(DeliveryGoodType.BULK);
        ledger.setIncomeUsd(incomeUsd);
        ledger.setCostUsd(allCostUsd);
        ledger.setProfitDate(profitDate);
        ledger.setQuantity(quantity);
        ledger.calculateProfit();

        return ledger;
    }

    /**
     * 构建物料出口利润账
     * <p>
     * 场景：国内采购物料卖给海外主体（物料跟随成衣）
     * <br>
     * 公式：物料出口利润 = 出口物料报关总价 − 批次结算金额
     * <br>
     * 规则：不归属成衣出货单（shipment=null）
     * <br>
     * 规则：成本来源为 receiptItem.settledAmount，汇率转换后转USD
     * </p>
     */
    private ShipmentProfitLedger buildMaterialProfitLedger(MaterialShipment materialShipment, MaterialPurchaseReceiptItem receiptItem, DeliveryRequest deliveryRequest, LocalDate profitDate) {
        var seller = deliveryRequest.getSeller();
        var buyer = deliveryRequest.getBuyer();
        if (seller == null || buyer == null) return null;

        // 公式：收入 = 出口物料报关总价
        var incomeUsd = materialShipment.getTotalAmount();
        if (incomeUsd == null || NumberUtil.isLessOrEqual(incomeUsd, BigDecimal.ZERO)) return null;

        // 公式：成本 = 批次结算金额（汇率转换后转USD）
        var costUsd = BigDecimal.ZERO;
        if (receiptItem != null && receiptItem.getSettledAmount() != null) {
            var exchangeRate = materialShipment.getExchangeRate();
            if (exchangeRate != null && NumberUtil.isGreater(exchangeRate, BigDecimal.ZERO)) {
                costUsd = receiptItem.getSettledAmount().divide(exchangeRate, 2, RoundingMode.HALF_UP);
            } else {
                costUsd = receiptItem.getSettledAmount();
            }
        }

        var quantity = materialShipment.getShipQuantity() != null ? materialShipment.getShipQuantity().intValue() : 0;

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(null);
        ledger.setMaterialShipmentId(materialShipment.getId());
        ledger.setBusinessMode(deliveryRequest.getBusinessMode());
        ledger.setOwnerCompany(seller);
        ledger.setOwnerType(OwnerType.COMPANY);
        ledger.setOwnerName(seller.getShortName() != null ? seller.getShortName() : seller.getName());
        ledger.setCounterpartyCompany(buyer);
        ledger.setCounterpartyType(CounterpartyType.COMPANY);
        ledger.setCounterpartyName(buyer.getShortName() != null ? buyer.getShortName() : buyer.getName());
        ledger.setProfitType(ShipmentProfitLedgerType.MATERIAL_EXPORT);
        ledger.setGoodType(DeliveryGoodType.MATERIAL);
        ledger.setIncomeUsd(incomeUsd);
        ledger.setCostUsd(costUsd);
        ledger.setProfitDate(profitDate);
        ledger.setQuantity(quantity);
        ledger.calculateProfit();

        return ledger;
    }

    /**
     * 汇总国内成本
     * <p>
     * 公式：国内成本 = Σ(costLedgers WHERE isOverseas=false)
     * </p>
     */
    private BigDecimal sumDomesticCosts(List<ShipmentCostLedger> costLedgers) {
        return costLedgers.stream()
            .filter(c -> !Boolean.TRUE.equals(c.getIsOverseas()))
            .map(c -> c.getAmountUsd() != null ? c.getAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 汇总国外成本
     * <p>
     * 公式：国外成本 = Σ(costLedgers WHERE isOverseas=true)
     * </p>
     */
    private BigDecimal sumOverseasCosts(List<ShipmentCostLedger> costLedgers) {
        return costLedgers.stream()
            .filter(c -> Boolean.TRUE.equals(c.getIsOverseas()))
            .map(c -> c.getAmountUsd() != null ? c.getAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 汇总全部成本
     * <p>
     * 公式：全部成本 = Σ(costLedgers)
     * </p>
     */
    private BigDecimal sumAllCosts(List<ShipmentCostLedger> costLedgers) {
        return costLedgers.stream()
            .map(c -> c.getAmountUsd() != null ? c.getAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 查找出运委托（成衣）
     */
    private DeliveryRequest findDeliveryRequest(BulkShipment shipment) {
        var requestId = shipment.getDeliveryRequestId();
        if (requestId == null) return null;
        return deliveryRequestRepository.findById(requestId).orElse(null);
    }

    /**
     * 查找出运委托（物料）
     */
    private DeliveryRequest findDeliveryRequestByMaterialShipment(MaterialShipment materialShipment) {
        var requestId = materialShipment.getDeliveryRequestId();
        if (requestId == null) return null;
        return deliveryRequestRepository.findById(requestId).orElse(null);
    }

    /**
     * 查找物料出运记录
     */
    private MaterialShipment findMaterialShipment(MaterialPurchaseReceiptItem receiptItem) {
        if (receiptItem == null) return null;
        return receiptItem.getMaterialShipment();
    }
}
