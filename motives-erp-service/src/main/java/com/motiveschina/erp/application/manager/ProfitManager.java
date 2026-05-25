package com.motiveschina.erp.application.manager;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCostRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.customs.CustomsAcceptance;
import com.motiveschina.erp.domain.shipment.customs.CustomsAcceptanceRepository;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderRepository;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedger;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedgerRepository;
import com.motiveschina.erp.domain.financial.profit.ShipmentProfitLedger;
import com.motiveschina.erp.domain.financial.profit.ShipmentProfitLedgerRepository;
import com.motiveschina.erp.domain.core.model.ProfitType;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.CounterpartyType;
import com.motiveschina.erp.domain.core.model.OwnerType;
import com.motiveschina.erp.domain.core.model.Region;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.AmountUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
 *   <li>规则：归属主体为 ShipmentOrder.seller（国内主体）</li>
 *   <li>规则：交易对手为 ShipmentOrder.buyer（海外主体）</li>
 * </ul>
 *
 * <h4>成衣销售利润账（B段）</h4>
 * <ul>
 *   <li>公式：B段利润 = 成衣出运单价 × 出运数量 − 国外主体所有成本</li>
 *   <li>场景：成本单生效时生成</li>
 *   <li>规则：归属主体为 ShipmentOrder.buyer（海外主体）</li>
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
 *   <li>成本单提交 → BulkCostService.submit()</li>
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
    private final ShipmentOrderRepository shipmentOrderRepository;
    private final CustomsAcceptanceRepository customsAcceptanceRepository;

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
        AssertionUtils.must(CollUtil.isNotEmpty(shipments), "出货单不能为空");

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
        AssertionUtils.mustNotNull(shipment, "出货单不能为空");
        AssertionUtils.must(
            Boolean.TRUE.equals(shipment.getIsProfitLedgered()),
            "状态不一致，预期已入账"
        );

        // 规则：删除成衣利润账
        profitLedgerRepository.deleteByShipmentId(shipment.getId());

        // 规则：删除物料利润账（本次走货关联的物料批次）
        var materialCosts = bulkMaterialCostRepository.findByBulkShipment_IdIn(List.of(shipment.getId()));
        if (materialCosts != null && !materialCosts.isEmpty()) {
            for (var mc : materialCosts) {
                var receiptItem = mc.getMaterialBatch();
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
     * 生效利润账（关务受理）
     * <p>
     * 场景：关务受理提交生效时，生成利润账
     * <br>
     * 规则：从关务受理获取 seller/buyer
     * <br>
     * 规则：通过 customsAcceptanceId 查询关联的 BulkShipment 和 MaterialShipment
     * <br>
     * 规则：生成 A段利润账（EXPORT）- seller=关务受理卖方，buyer=关务受理买方
     * <br>
     * 规则：生成 B段利润账（SALES）- owner=关务受理买方/卖方，customer=出货单客户
     * <br>
     * 规则：生成物料出口利润账 - seller=关务受理卖方，buyer=关务受理买方
     * <br>
     * 规则：入账后标记 isProfitLedgered = true
     * </p>
     */
    public void generateProfitLedgers(CustomsAcceptance customsAcceptance) {
        AssertionUtils.mustNotNull(customsAcceptance, "关务受理不能为空");

        var seller = customsAcceptance.getSeller();
        var buyer = customsAcceptance.getBuyer();
        var customer = customsAcceptance.getCustomer();

        // 规则：必须有 seller 和 buyer 才生成利润账
        if (seller == null && buyer == null) return;

        List<ShipmentProfitLedger> ledgers = new ArrayList<>();

        // 1. 查询关务受理关联的成衣出货单
        var bulkShipments = bulkShipmentRepository.findByCustomsAcceptanceId(customsAcceptance.getId());
        if (CollUtil.isNotEmpty(bulkShipments)) {
            for (var shipment : bulkShipments) {
                // 规则：入账前校验 canProfit()，防止重复入账
                if (!shipment.canProfit()) continue;

                // 规则：生成成衣利润账（使用关务受理的 seller/buyer）
                ledgers.addAll(generateBulkProfitLedgers(shipment, customsAcceptance, seller, buyer, customer));

                // 规则：入账后标记 isProfitLedgered = true
                shipment.markProfitLedgered();
                bulkShipmentRepository.save(shipment);
            }
        }

        // 2. 查询关务受理关联的物料出货单
        var materialShipments = materialShipmentRepository.findByCustomsAcceptanceId(customsAcceptance.getId());
        if (CollUtil.isNotEmpty(materialShipments)) {
            for (var materialShipment : materialShipments) {
                // 规则：入账前校验 canProfit()，防止重复入账
                if (!materialShipment.canProfit()) continue;

                // 规则：生成物料利润账（使用关务受理的 seller/buyer）
                var ledger = buildMaterialProfitLedgerForDeclaration(materialShipment, seller, buyer);
                if (ledger != null) {
                    ledgers.add(ledger);
                    materialShipment.markProfitLedgered();
                    materialShipmentRepository.save(materialShipment);
                }
            }
        }

        profitLedgerRepository.saveAll(ledgers);
    }

    /**
     * 撤销利润账（关务受理）
     * <p>
     * 场景：关务受理撤销时，统一删除利润账
     * <br>
     * 规则：删除成衣利润账 → 删除物料利润账 → 还原状态
     * </p>
     */
    public void revokeProfitLedgers(CustomsAcceptance customsAcceptance) {
        AssertionUtils.mustNotNull(customsAcceptance, "关务受理不能为空");

        var acceptanceId = customsAcceptance.getId();

        // 1. 查询关务受理关联的成衣出货单并撤销利润账
        var bulkShipments = bulkShipmentRepository.findByCustomsAcceptanceId(acceptanceId);
        if (CollUtil.isNotEmpty(bulkShipments)) {
            var shipmentIds = bulkShipments.stream()
                .filter(s -> Boolean.TRUE.equals(s.getIsProfitLedgered()))
                .map(BulkShipment::getId)
                .collect(Collectors.toList());

            if (CollUtil.isNotEmpty(shipmentIds)) {
                // 规则：删除成衣利润账
                profitLedgerRepository.deleteByShipmentIdIn(shipmentIds);

                // 规则：还原成衣状态
                for (var shipment : bulkShipments) {
                    if (Boolean.TRUE.equals(shipment.getIsProfitLedgered())) {
                        shipment.clearProfitLedgered();
                        bulkShipmentRepository.save(shipment);
                    }
                }
            }
        }

        // 2. 查询关务受理关联的物料出货单并撤销利润账
        var materialShipments = materialShipmentRepository.findByCustomsAcceptanceId(acceptanceId);
        if (CollUtil.isNotEmpty(materialShipments)) {
            var materialShipmentIds = materialShipments.stream()
                .filter(s -> Boolean.TRUE.equals(s.getIsProfitLedgered()))
                .map(MaterialShipment::getId)
                .collect(Collectors.toList());

            if (CollUtil.isNotEmpty(materialShipmentIds)) {
                // 规则：删除物料利润账
                profitLedgerRepository.deleteByMaterialShipmentIdIn(materialShipmentIds);

                // 规则：还原物料状态
                for (var materialShipment : materialShipments) {
                    if (Boolean.TRUE.equals(materialShipment.getIsProfitLedgered())) {
                        materialShipment.clearProfitLedgered();
                        materialShipmentRepository.save(materialShipment);
                    }
                }
            }
        }
    }

    /**
     * 生成成衣利润账（关务受理）
     * <p>
     * 场景：关务受理生效时，使用关务受理的 seller/buyer 生成利润账
     * <br>
     * 规则：A段利润账（EXPORT）- seller=关务受理卖方，buyer=关务受理买方
     * <br>
     * 规则：B段利润账（SALES）- owner=关务受理买方/卖方，customer=出货单客户
     * <br>
     * 公式：A段利润 = 成衣出口单价 × 出口数量 − 国内成本
     * <br>
     * 公式：B段利润 = 成衣出运单价 × 出运数量 − 国外成本
     * </p>
     */
    private List<ShipmentProfitLedger> generateBulkProfitLedgers(BulkShipment shipment, CustomsAcceptance customsAcceptance, Company seller, Company buyer, Customer declarationCustomer) {
        List<ShipmentProfitLedger> ledgers = new ArrayList<>();

        var profitDate = shipment.getShipDate();
        var quantity = shipment.getShipQuantity() != null ? shipment.getShipQuantity() : 0;
        var shipmentCustomer = shipment.getCustomer();

        // 规则：从 Repository 读取成本账
        var costLedgers = costLedgerRepository.findByShipmentId(shipment.getId());

        // 公式：国内成本 = Σ(costLedgers WHERE ownerRegion=DOMESTIC)
        var domesticCostUsd = sumDomesticCosts(costLedgers);

        // 公式：国外成本 = Σ(costLedgers WHERE ownerRegion=OVERSEAS)
        var overseasCostUsd = sumOverseasCosts(costLedgers);

        // 公式：全部成本 = Σ(costLedgers)
        var allCostUsd = sumAllCosts(costLedgers);

        // 规则：生成 A段利润账（EXPORT）
        // seller=关务受理卖方，buyer=关务受理买方
        if (seller != null && buyer != null) {
            var exportLedger = buildBulkExportLedgerForDeclaration(shipment, seller, buyer, profitDate, quantity, domesticCostUsd);
            if (exportLedger != null) {
                ledgers.add(exportLedger);
            }
        }

        // 规则：生成 B段利润账（SALES）
        // owner=关务受理买方（海外走货）或关务受理卖方（国内走货）
        // customer=出货单客户（优先）或关务受理客户
        var bSegmentCustomer = shipmentCustomer != null ? shipmentCustomer : declarationCustomer;
        if (bSegmentCustomer != null) {
            var owner = buyer != null ? buyer : seller;
            if (owner != null) {
                var salesLedger = buildBulkSalesLedgerForDeclaration(shipment, owner, bSegmentCustomer, profitDate, quantity, overseasCostUsd);
                if (salesLedger != null) {
                    ledgers.add(salesLedger);
                }
            }
        }

        // 规则：生成集团毛利账（MARGIN）
        var marginLedger = buildBulkMarginLedgerForDeclaration(shipment, profitDate, quantity, allCostUsd);
        if (marginLedger != null) {
            ledgers.add(marginLedger);
        }

        return ledgers;
    }

    /**
     * 构建 A段利润账（EXPORT）- 关务受理
     * <p>
     * 场景：国内主体卖给海外主体
     * <br>
     * 公式：A段利润 = 成衣出口单价 × 出口数量 − 国内成本
     * <br>
     * 规则：seller=关务受理卖方，buyer=关务受理买方
     * </p>
     */
    private ShipmentProfitLedger buildBulkExportLedgerForDeclaration(BulkShipment shipment, Company seller, Company buyer, LocalDate profitDate, Integer quantity, BigDecimal domesticCostUsd) {
        // 公式：收入 = 成衣出口单价 × 出口数量
        var customsUnitPrice = shipment.getCustomsUnitPrice();
        if (customsUnitPrice == null || NumberUtil.isLessOrEqual(customsUnitPrice, BigDecimal.ZERO)) return null;

        var incomeUsd = customsUnitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(shipment);
        ledger.setBusinessMode(BusinessMode.OVERSEAS_SHIPMENT);
        ledger.setOwnerCompany(seller);
        ledger.setOwnerType(OwnerType.COMPANY);
        ledger.setOwnerName(seller.getShortName() != null ? seller.getShortName() : seller.getName());
        ledger.setCounterpartyCompany(buyer);
        ledger.setCounterpartyType(CounterpartyType.COMPANY);
        ledger.setCounterpartyName(buyer.getShortName() != null ? buyer.getShortName() : buyer.getName());
        ledger.setProfitType(ProfitType.BULK_EXPORT);
        ledger.setGoodType(GoodType.BULK);
        ledger.setIncomeUsd(incomeUsd);
        ledger.setCostUsd(domesticCostUsd);
        ledger.setProfitDate(profitDate);
        ledger.setQuantity(quantity);
        ledger.calculateProfit();

        return ledger;
    }

    /**
     * 构建 B段利润账（SALES）- 关务受理
     * <p>
     * 场景：海外主体/国内主体卖给客户
     * <br>
     * 公式：B段利润 = 成衣出运单价 × 出运数量 − 国外成本
     * <br>
     * 规则：owner=关务受理买方/卖方，customer=出货单客户
     * </p>
     */
    private ShipmentProfitLedger buildBulkSalesLedgerForDeclaration(BulkShipment shipment, Company owner, Customer customer, LocalDate profitDate, Integer quantity, BigDecimal overseasCostUsd) {
        // 公式：收入 = 成衣出运单价 × 出运数量
        var shippingUnitPrice = shipment.getShippingUnitPrice();
        if (shippingUnitPrice == null || NumberUtil.isLessOrEqual(shippingUnitPrice, BigDecimal.ZERO)) return null;

        var incomeUsd = shippingUnitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(shipment);
        ledger.setBusinessMode(BusinessMode.OVERSEAS_SHIPMENT);
        ledger.setOwnerCompany(owner);
        ledger.setOwnerType(OwnerType.COMPANY);
        ledger.setOwnerName(owner.getShortName() != null ? owner.getShortName() : owner.getName());
        ledger.setCounterpartyCustomer(customer);
        ledger.setCounterpartyType(CounterpartyType.CUSTOMER);
        ledger.setCounterpartyName(customer.getName());
        ledger.setProfitType(ProfitType.BULK_SALES);
        ledger.setGoodType(GoodType.BULK);
        ledger.setIncomeUsd(incomeUsd);
        ledger.setCostUsd(overseasCostUsd);
        ledger.setProfitDate(profitDate);
        ledger.setQuantity(quantity);
        ledger.calculateProfit();

        return ledger;
    }

    /**
     * 构建集团毛利账（MARGIN）- 关务受理
     * <p>
     * 场景：集团整体毛利
     * <br>
     * 公式：集团毛利 = 成衣出运单价 × 出运数量 − 所有成本
     * <br>
     * 规则：归属主体和交易对手为空
     * </p>
     */
    private ShipmentProfitLedger buildBulkMarginLedgerForDeclaration(BulkShipment shipment, LocalDate profitDate, Integer quantity, BigDecimal allCostUsd) {
        // 公式：收入 = 成衣出运单价 × 出运数量
        var shippingUnitPrice = shipment.getShippingUnitPrice();
        if (shippingUnitPrice == null || NumberUtil.isLessOrEqual(shippingUnitPrice, BigDecimal.ZERO)) return null;

        var incomeUsd = shippingUnitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(shipment);
        ledger.setBusinessMode(BusinessMode.OVERSEAS_SHIPMENT);
        ledger.setProfitType(ProfitType.BULK_MARGIN);
        ledger.setGoodType(GoodType.BULK);
        ledger.setIncomeUsd(incomeUsd);
        ledger.setCostUsd(allCostUsd);
        ledger.setProfitDate(profitDate);
        ledger.setQuantity(quantity);
        ledger.calculateProfit();

        return ledger;
    }

    /**
     * 构建物料出口利润账（关务受理）
     * <p>
     * 场景：物料出口报关
     * <br>
     * 公式：物料出口利润 = 出口物料报关总价 − 批次成本
     * <br>
     * 规则：seller=关务受理卖方，buyer=关务受理买方
     * <br>
     * 规则：不归属成衣出货单（shipment=null）
     * </p>
     */
    private ShipmentProfitLedger buildMaterialProfitLedgerForDeclaration(MaterialShipment materialShipment, Company seller, Company buyer) {
        if (seller == null || buyer == null) return null;

        // 公式：收入 = 出口物料报关总价
        var incomeUsd = materialShipment.getTotalAmount();
        if (incomeUsd == null || NumberUtil.isLessOrEqual(incomeUsd, BigDecimal.ZERO)) return null;

        // 公式：成本 = 批次结算金额（汇率转换后转USD）
        var costUsd = BigDecimal.ZERO;
        var materialBatch = materialShipment.getMaterialBatch();
        if (materialBatch != null && materialBatch.getSettledAmount() != null) {
            var exchangeRate = materialShipment.getExchangeRate();
            if (exchangeRate != null && NumberUtil.isGreater(exchangeRate, BigDecimal.ZERO)) {
                costUsd = materialBatch.getSettledAmount().divide(exchangeRate, 2, RoundingMode.HALF_UP);
            } else {
                costUsd = materialBatch.getSettledAmount();
            }
        }

        var quantity = materialShipment.getShipQuantity() != null ? materialShipment.getShipQuantity().intValue() : 0;

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(null);
        ledger.setMaterialShipmentId(materialShipment.getId());
        ledger.setBusinessMode(BusinessMode.DOMESTIC_PURCHASE_EXPORT);
        ledger.setOwnerCompany(seller);
        ledger.setOwnerType(OwnerType.COMPANY);
        ledger.setOwnerName(seller.getShortName() != null ? seller.getShortName() : seller.getName());
        ledger.setCounterpartyCompany(buyer);
        ledger.setCounterpartyType(CounterpartyType.COMPANY);
        ledger.setCounterpartyName(buyer.getShortName() != null ? buyer.getShortName() : buyer.getName());
        ledger.setProfitType(ProfitType.MATERIAL_EXPORT);
        ledger.setGoodType(GoodType.MATERIAL);
        ledger.setIncomeUsd(incomeUsd);
        ledger.setCostUsd(costUsd);
        ledger.setProfitDate(materialShipment.getIsStocked() != null ? LocalDate.now() : null);
        ledger.setQuantity(quantity);
        ledger.calculateProfit();

        return ledger;
    }

    /**
     * 生成成衣利润账
     * <p>
     * 场景：根据成本账汇总计算三段利润账
     * <br>
     * 规则：生成 BULK_EXPORT + BULK_SALES + BULK_MARGIN 三种利润账
     * <br>
     * 规则：成本数据从 ShipmentCostLedgerRepository 查询
     * <br>
     * 规则：seller/buyer 从关务受理获取
     * </p>
     */
    private List<ShipmentProfitLedger> generateBulkProfitLedgers(BulkShipment shipment) {
        List<ShipmentProfitLedger> ledgers = new ArrayList<>();

        // 规则：从出运委托获取业务参数
        var shipmentOrder = findShipmentOrder(shipment);
        if (shipmentOrder == null) return ledgers;

        // 规则：seller/buyer 从关务受理获取
        var customsAcceptance = findCustomsAcceptance(shipmentOrder);
        var seller = customsAcceptance != null ? customsAcceptance.getSeller() : null;
        var buyer = customsAcceptance != null ? customsAcceptance.getBuyer() : null;
        var customer = shipment.getCustomer();

        // 规则：businessMode 从报关委托获取
        var businessMode = findBusinessMode(customsAcceptance);

        // 规则：OTHER 模式不生成利润账
        if (businessMode == BusinessMode.OTHER) return ledgers;

        // 规则：必须有 seller 才生成利润账
        if (seller == null) return ledgers;

        var profitDate = shipment.getShipDate();
        var quantity = shipment.getShipQuantity() != null ? shipment.getShipQuantity() : 0;

        // 规则：从 Repository 读取成本账
        var costLedgers = costLedgerRepository.findByShipmentId(shipment.getId());

        // 公式：国内成本 = Σ(costLedgers WHERE ownerRegion=DOMESTIC)
        var domesticCostUsd = sumDomesticCosts(costLedgers);

        // 公式：国外成本 = Σ(costLedgers WHERE ownerRegion=OVERSEAS)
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
        var materialCosts = bulkMaterialCostRepository.findByBulkShipment_IdIn(List.of(shipment.getId()));
        if (materialCosts == null || materialCosts.isEmpty()) return;

        for (var mc : materialCosts) {
            var receiptItem = mc.getMaterialBatch();
            if (receiptItem == null) continue;

            // 规则：找到物料出运记录
            var materialShipment = findMaterialShipment(receiptItem);
            if (materialShipment == null) continue;

            // 规则：检查是否已入账
            if (!materialShipment.canProfit()) continue;

            // 规则：检查业务模式（只有 DOMESTIC_PURCHASE_EXPORT 才生成）
            var shipmentOrder = findShipmentOrderByMaterialShipment(materialShipment);
            var customsAcceptance = findCustomsAcceptance(shipmentOrder);
            var businessMode = findBusinessMode(customsAcceptance);
            if (shipmentOrder == null || businessMode != BusinessMode.DOMESTIC_PURCHASE_EXPORT) continue;

            // 规则：生成物料利润账
            var ledger = buildMaterialProfitLedger(materialShipment, receiptItem, shipmentOrder, shipment.getShipDate());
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
        ledger.setProfitType(ProfitType.BULK_EXPORT);
        ledger.setGoodType(GoodType.BULK);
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
        ledger.setProfitType(ProfitType.BULK_SALES);
        ledger.setGoodType(GoodType.BULK);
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
        ledger.setProfitType(ProfitType.BULK_MARGIN);
        ledger.setGoodType(GoodType.BULK);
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
     * <br>
     * 规则：seller/buyer 从关务受理获取
     * </p>
     */
    private ShipmentProfitLedger buildMaterialProfitLedger(MaterialShipment materialShipment, MaterialBatch receiptItem, ShipmentOrder shipmentOrder, LocalDate profitDate) {
        // 规则：seller/buyer 从关务受理获取
        var customsAcceptance = findCustomsAcceptance(shipmentOrder);
        var seller = customsAcceptance != null ? customsAcceptance.getSeller() : null;
        var buyer = customsAcceptance != null ? customsAcceptance.getBuyer() : null;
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

        var businessMode = findBusinessMode(customsAcceptance);

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(null);
        ledger.setMaterialShipmentId(materialShipment.getId());
        ledger.setBusinessMode(businessMode);
        ledger.setOwnerCompany(seller);
        ledger.setOwnerType(OwnerType.COMPANY);
        ledger.setOwnerName(seller.getShortName() != null ? seller.getShortName() : seller.getName());
        ledger.setCounterpartyCompany(buyer);
        ledger.setCounterpartyType(CounterpartyType.COMPANY);
        ledger.setCounterpartyName(buyer.getShortName() != null ? buyer.getShortName() : buyer.getName());
        ledger.setProfitType(ProfitType.MATERIAL_EXPORT);
        ledger.setGoodType(GoodType.MATERIAL);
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
     * 公式：国内成本 = Σ(costLedgers WHERE ownerRegion=DOMESTIC)
     * </p>
     */
    private BigDecimal sumDomesticCosts(List<ShipmentCostLedger> costLedgers) {
        return costLedgers.stream()
            .filter(c -> c.getOwnerRegion() == Region.DOMESTIC)
            .map(c -> AmountUtil.roundMoney(c.getAmountUsd() != null ? c.getAmountUsd() : BigDecimal.ZERO))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 汇总国外成本
     * <p>
     * 公式：国外成本 = Σ(costLedgers WHERE ownerRegion=OVERSEAS)
     * </p>
     */
    private BigDecimal sumOverseasCosts(List<ShipmentCostLedger> costLedgers) {
        return costLedgers.stream()
            .filter(c -> c.getOwnerRegion() == Region.OVERSEAS)
            .map(c -> AmountUtil.roundMoney(c.getAmountUsd() != null ? c.getAmountUsd() : BigDecimal.ZERO))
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
            .map(c -> AmountUtil.roundMoney(c.getAmountUsd() != null ? c.getAmountUsd() : BigDecimal.ZERO))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 查找出运委托（成衣）
     */
    private ShipmentOrder findShipmentOrder(BulkShipment shipment) {
        var requestId = shipment.getShipmentOrderId();
        if (requestId == null) return null;
        return shipmentOrderRepository.findById(requestId).orElse(null);
    }

    /**
     * 查找出运委托（物料）
     */
    private ShipmentOrder findShipmentOrderByMaterialShipment(MaterialShipment materialShipment) {
        var requestId = materialShipment.getShipmentOrderId();
        if (requestId == null) return null;
        return shipmentOrderRepository.findById(requestId).orElse(null);
    }

    /**
     * 查找关务受理
     */
    private CustomsAcceptance findCustomsAcceptance(ShipmentOrder shipmentOrder) {
        if (shipmentOrder == null || shipmentOrder.getCustomsAcceptanceId() == null) return null;
        return customsAcceptanceRepository.findById(shipmentOrder.getCustomsAcceptanceId()).orElse(null);
    }

    /**
     * 查找业务模式（从出运委托获取）
     */
    private BusinessMode findBusinessMode(CustomsAcceptance customsAcceptance) {
        if (customsAcceptance == null) return BusinessMode.OTHER;
        var shipmentOrders = shipmentOrderRepository.findByCustomsAcceptanceId(customsAcceptance.getId());
        if (shipmentOrders == null || shipmentOrders.isEmpty()) return BusinessMode.OTHER;
        return shipmentOrders.get(0).getBusinessMode();
    }

    /**
     * 查找物料出运记录
     */
    private MaterialShipment findMaterialShipment(MaterialBatch receiptItem) {
        if (receiptItem == null) return null;
        return receiptItem.getMaterialShipment();
    }
}
