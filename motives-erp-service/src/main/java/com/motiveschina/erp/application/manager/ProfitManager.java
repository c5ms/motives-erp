package com.motiveschina.erp.application.manager;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCostRepository;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipment;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentRepository;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrder;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrderRepository;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedger;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedgerRepository;
import com.motiveschina.erp.domain.financial.profit.ShipmentProfitLedger;
import com.motiveschina.erp.domain.financial.profit.ShipmentProfitLedgerRepository;
import com.motiveschina.erp.domain.core.model.ProfitType;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.shipment.material.MaterialExport;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.BuyerType;
import com.motiveschina.erp.domain.shipment.material.MaterialExportRepository;
import com.motiveschina.erp.domain.sys.partner.Factory;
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
 *   <li>规则：归属主体为 ExportOrder.seller（国内主体）</li>
 *   <li>规则：交易对手为 ExportOrder.buyer（海外主体）</li>
 * </ul>
 *
 * <h4>成衣销售利润账（B段）</h4>
 * <ul>
 *   <li>公式：B段利润 = 成衣出口单价 × 出运数量 − 国外主体所有成本</li>
 *   <li>场景：成本单生效时生成</li>
 *   <li>规则：归属主体为 ExportOrder.buyer（海外主体）</li>
 *   <li>规则：交易对手为 BulkShipment.customer</li>
 * </ul>
 *
 * <h4>集团成衣毛利账</h4>
 * <ul>
 *   <li>公式：集团毛利 = 成衣出口单价 × 出运数量 − 所有成本</li>
 *   <li>场景：成本单生效时生成</li>
 *   <li>规则：归属主体和交易对手为空</li>
 * </ul>
 *
 * <h4>物料出口利润账</h4>
 * <ul>
 *   <li>公式：物料出口利润 = 出口物料报关总价 − 本次走货消耗物料成本</li>
 *   <li>场景：成本单生效时生成（物料跟随成衣）</li>
 *   <li>规则：不归属成衣出货单（shipment=null）</li>
 *   <li>规则：通过 materialExportId 关联物料出货单</li>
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
    private final MaterialExportRepository materialExportRepository;
    private final ExportOrderRepository shipmentOrderRepository;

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

                var materialExport = findMaterialExport(receiptItem);
                if (materialExport == null) continue;

                if (Boolean.TRUE.equals(materialExport.getIsProfitLedgered())) {
                    profitLedgerRepository.deleteByMaterialExportId(materialExport.getId());
                    materialExport.clearProfitLedgered();
                    materialExportRepository.save(materialExport);
                }
            }
        }

        // 规则：还原成衣状态
        shipment.clearProfitLedgered();
        bulkShipmentRepository.save(shipment);
    }

    /**
     * 生效利润账（出口单）
     * <p>
     * 场景：出口单提交生效时，生成利润账
     * <br>
     * 规则：从出口单获取 seller/buyer/businessMode
     * <br>
     * 规则：通过 exportOrderId 查询关联的 BulkShipment 和 MaterialExport
     * <br>
     * 规则：生成 A段利润账（EXPORT）- seller=出口单卖方，buyer=出口单买方
     * <br>
     * 规则：生成 B段利润账（SALES）- owner=出口单买方/卖方，customer=出货单客户
     * <br>
     * 规则：生成物料出口利润账 - seller=出口单卖方，buyer=出口单买方
     * <br>
     * 规则：利润账关联到 exportOrderId
     * <br>
     * 规则：入账后标记 isProfitLedgered = true
     * </p>
     */
    public void generateProfitLedgers(ExportOrder exportOrder) {
        AssertionUtils.mustNotNull(exportOrder, "出口单不能为空");

        var seller = exportOrder.getSeller();
        var buyerType = exportOrder.getBuyerType();
        var businessMode = exportOrder.getBusinessMode();

        // 规则：无业务模式不生成利润账
        if (businessMode == null) return;

        // 规则：必须有 seller 和 buyer 才生成利润账
        if (seller == null && buyerType == null) return;

        List<ShipmentProfitLedger> ledgers = new ArrayList<>();
        var exportOrderId = exportOrder.getId();

        // 1. 查询出口单关联的成衣出货单
        var bulkShipments = bulkShipmentRepository.findByExportOrderId(exportOrderId);
        if (CollUtil.isNotEmpty(bulkShipments)) {
            for (var shipment : bulkShipments) {
                // 规则：入账前校验 canProfit()，防止重复入账
                if (!shipment.canProfit()) continue;

                // 规则：生成成衣利润账（使用出口单的 seller/buyerType/buyerXxx/businessMode）
                ledgers.addAll(generateBulkProfitLedgersForExportOrder(shipment, exportOrder, seller, buyerType, exportOrder.getBuyerCustomer(), exportOrder.getBuyerCompany(), exportOrder.getBuyerFactory()));

                // 规则：入账后标记 isProfitLedgered = true
                shipment.markProfitLedgered();
                bulkShipmentRepository.save(shipment);
            }
        }

        // 2. 查询出口单关联的物料出货单
        var materialExports = materialExportRepository.findByExportOrderId(exportOrderId);
        if (CollUtil.isNotEmpty(materialExports)) {
            for (var materialExport : materialExports) {
                // 规则：入账前校验 canProfit()，防止重复入账
                if (!materialExport.canProfit()) continue;

                // 规则：生成物料利润账（使用出口单的 seller/buyer）
                var ledger = buildMaterialProfitLedgerForExportOrder(materialExport, exportOrder, seller, buyerType, exportOrder.getBuyerCustomer(), exportOrder.getBuyerCompany(), exportOrder.getBuyerFactory());
                if (ledger != null) {
                    ledgers.add(ledger);
                    materialExport.markProfitLedgered();
                    materialExportRepository.save(materialExport);
                }
            }
        }

        profitLedgerRepository.saveAll(ledgers);
    }

    /**
     * 撤销利润账（出口单）
     * <p>
     * 场景：出口单撤销时，统一删除利润账
     * <br>
     * 规则：删除成衣利润账 → 删除物料利润账 → 还原状态
     * <br>
     * 规则：通过 exportOrderId 删除利润账
     * </p>
     */
    public void revokeProfitLedgers(ExportOrder exportOrder) {
        AssertionUtils.mustNotNull(exportOrder, "出口单不能为空");

        var exportOrderId = exportOrder.getId();

        // 1. 查询出口单关联的成衣出货单并撤销利润账
        var bulkShipments = bulkShipmentRepository.findByExportOrderId(exportOrderId);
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

        // 2. 查询出口单关联的物料出货单并撤销利润账
        var materialExports = materialExportRepository.findByExportOrderId(exportOrderId);
        if (CollUtil.isNotEmpty(materialExports)) {
            var materialExportIds = materialExports.stream()
                .filter(s -> Boolean.TRUE.equals(s.getIsProfitLedgered()))
                .map(MaterialExport::getId)
                .collect(Collectors.toList());

            if (CollUtil.isNotEmpty(materialExportIds)) {
                // 规则：删除物料利润账
                profitLedgerRepository.deleteByMaterialExportIdIn(materialExportIds);

                // 规则：还原物料状态
                for (var materialExport : materialExports) {
                    if (Boolean.TRUE.equals(materialExport.getIsProfitLedgered())) {
                        materialExport.clearProfitLedgered();
                        materialExportRepository.save(materialExport);
                    }
                }
            }
        }
    }

    /**
     * 生成成衣利润账（出口单）
     * <p>
     * 场景：出口单生效时，使用出口单的 seller/buyer/businessMode 生成利润账
     * <br>
     * 规则：A段利润账（EXPORT）- seller=出口单卖方，buyer=出口单买方
     * <br>
     * 规则：B段利润账（SALES）- owner=出口单买方/卖方，customer=出货单客户
     * <br>
     * 规则：利润账关联到 exportOrderId
     * <br>
     * 公式：A段利润 = 成衣出口单价 × 出口数量 − 国内成本
     * <br>
     * 公式：B段利润 = 成衣出口单价 × 出运数量 − 国外成本
     * </p>
     */
    private List<ShipmentProfitLedger> generateBulkProfitLedgersForExportOrder(BulkShipment shipment, ExportOrder exportOrder, Company seller, BuyerType buyerType, Customer buyerCustomer, Company buyerCompany, Factory buyerFactory) {
        List<ShipmentProfitLedger> ledgers = new ArrayList<>();

        var profitDate = shipment.getShipDate();
        var quantity = shipment.getShipQuantity() != null ? shipment.getShipQuantity() : 0;
        var shipmentCustomer = shipment.getCustomer();
        var businessMode = exportOrder.getBusinessMode();
        var exportOrderId = exportOrder.getId();

        // 规则：从 Repository 读取成本账
        var costLedgers = costLedgerRepository.findByShipmentId(shipment.getId());

        // 公式：国内成本 = Σ(costLedgers WHERE ownerRegion=DOMESTIC)
        var domesticCostUsd = sumDomesticCosts(costLedgers);

        // 公式：国外成本 = Σ(costLedgers WHERE ownerRegion=OVERSEAS)
        var overseasCostUsd = sumOverseasCosts(costLedgers);

        // 公式：全部成本 = Σ(costLedgers)
        var allCostUsd = sumAllCosts(costLedgers);

        // 规则：生成 A段利润账（EXPORT）- 仅国外成衣走货，且 buyerType=COMPANY
        // seller=出口单卖方，buyer=出口单买方主体
        if (businessMode == BusinessMode.OVERSEAS_BULK_DELIVERY && seller != null && buyerType == BuyerType.COMPANY && buyerCompany != null) {
            var exportLedger = buildBulkExportLedgerForExportOrder(shipment, exportOrderId, seller, buyerCompany, businessMode, profitDate, quantity, domesticCostUsd);
            if (exportLedger != null) {
                ledgers.add(exportLedger);
            }
        }

        // 规则：生成 B段利润账（SALES）
        // owner=出口单买方主体（国外成衣走货）或出口单卖方（国内成衣出口）
        // customer=出货单客户
        if (shipmentCustomer != null) {
            var owner = businessMode == BusinessMode.OVERSEAS_BULK_DELIVERY ? buyerCompany : seller;
            if (owner != null) {
                var salesLedger = buildBulkSalesLedgerForExportOrder(shipment, exportOrderId, owner, shipmentCustomer, businessMode, profitDate, quantity, overseasCostUsd);
                if (salesLedger != null) {
                    ledgers.add(salesLedger);
                }
            }
        }

        // 规则：生成集团毛利账（MARGIN）
        var marginLedger = buildBulkMarginLedgerForExportOrder(shipment, exportOrderId, businessMode, profitDate, quantity, allCostUsd);
        if (marginLedger != null) {
            ledgers.add(marginLedger);
        }

        return ledgers;
    }

    /**
     * 构建 A段利润账（EXPORT）- 出口单
     * <p>
     * 场景：国内主体卖给海外主体
     * <br>
     * 公式：A段利润 = 成衣出口单价 × 出口数量 − 国内成本
     * <br>
     * 规则：seller=出口单卖方，buyer=出口单买方
     * <br>
     * 规则：关联到 exportOrderId
     * </p>
     */
    private ShipmentProfitLedger buildBulkExportLedgerForExportOrder(BulkShipment shipment, Long exportOrderId, Company seller, Company buyer, BusinessMode businessMode, LocalDate profitDate, Integer quantity, BigDecimal domesticCostUsd) {
        if (seller == null || buyer == null) return null;

        // 公式：收入 = 成衣出口单价 × 出口数量
        var customsUnitPrice = shipment.getCustomsUnitPrice();
        if (customsUnitPrice == null || NumberUtil.isLessOrEqual(customsUnitPrice, BigDecimal.ZERO)) return null;

        var incomeUsd = customsUnitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(shipment);
        ledger.setExportOrderId(exportOrderId);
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
     * 构建 B段利润账（SALES）- 出口单
     * <p>
     * 场景：海外主体/国内主体卖给客户
     * <br>
     * 公式：B段利润 = 成衣出口单价 × 出运数量 − 国外成本
     * <br>
     * 规则：owner=出口单买方/卖方，customer=出货单客户
     * <br>
     * 规则：关联到 exportOrderId
     * </p>
     */
    private ShipmentProfitLedger buildBulkSalesLedgerForExportOrder(BulkShipment shipment, Long exportOrderId, Company owner, Customer customer, BusinessMode businessMode, LocalDate profitDate, Integer quantity, BigDecimal overseasCostUsd) {
        if (owner == null || customer == null) return null;

        // 公式：收入 = 成衣出口单价 × 出运数量
        var shippingUnitPrice = shipment.getShippingUnitPrice();
        if (shippingUnitPrice == null || NumberUtil.isLessOrEqual(shippingUnitPrice, BigDecimal.ZERO)) return null;

        var incomeUsd = shippingUnitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(shipment);
        ledger.setExportOrderId(exportOrderId);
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
     * 构建集团毛利账（MARGIN）- 出口单
     * <p>
     * 场景：集团整体毛利
     * <br>
     * 公式：集团毛利 = 成衣出口单价 × 出运数量 − 所有成本
     * <br>
     * 规则：归属主体和交易对手为空
     * <br>
     * 规则：关联到 exportOrderId
     * </p>
     */
    private ShipmentProfitLedger buildBulkMarginLedgerForExportOrder(BulkShipment shipment, Long exportOrderId, BusinessMode businessMode, LocalDate profitDate, Integer quantity, BigDecimal allCostUsd) {
        // 公式：收入 = 成衣出口单价 × 出运数量
        var shippingUnitPrice = shipment.getShippingUnitPrice();
        if (shippingUnitPrice == null || NumberUtil.isLessOrEqual(shippingUnitPrice, BigDecimal.ZERO)) return null;

        var incomeUsd = shippingUnitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(shipment);
        ledger.setExportOrderId(exportOrderId);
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
     * 构建物料出口利润账（出口单）
     * <p>
     * 场景：物料出口报关
     * <br>
     * 公式：物料出口利润 = 出口物料报关总价 − 批次成本
     * <br>
     * 规则：seller=出口单卖方，buyer=出口单买方
     * <br>
     * 规则：不归属成衣出货单（shipment=null）
     * <br>
     * 规则：关联到 exportOrderId
     * </p>
     */
    private ShipmentProfitLedger buildMaterialProfitLedgerForExportOrder(MaterialExport materialExport, ExportOrder exportOrder, Company seller, BuyerType buyerType, Customer buyerCustomer, Company buyerCompany, Factory buyerFactory) {
        if (seller == null || buyerType == null) return null;

        // 公式：收入 = 出口物料报关总价
        var incomeUsd = materialExport.getTotalAmount();
        if (incomeUsd == null || NumberUtil.isLessOrEqual(incomeUsd, BigDecimal.ZERO)) return null;

        // 公式：成本 = 批次结算金额（汇率转换后转USD）
        var costUsd = BigDecimal.ZERO;
        var materialBatch = materialExport.getMaterialBatch();
        if (materialBatch != null && materialBatch.getSettledAmount() != null) {
            var exchangeRate = materialExport.getExchangeRate();
            if (exchangeRate != null && NumberUtil.isGreater(exchangeRate, BigDecimal.ZERO)) {
                costUsd = materialBatch.getSettledAmount().divide(exchangeRate, 2, RoundingMode.HALF_UP);
            } else {
                costUsd = materialBatch.getSettledAmount();
            }
        }

        var quantity = materialExport.getExportQuantity() != null ? materialExport.getExportQuantity().intValue() : 0;
        var businessMode = exportOrder.getBusinessMode();

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(null);
        ledger.setExportOrderId(exportOrder.getId());
        ledger.setMaterialExportId(materialExport.getId());
        ledger.setBusinessMode(businessMode);
        ledger.setOwnerCompany(seller);
        ledger.setOwnerType(OwnerType.COMPANY);
        ledger.setOwnerName(seller.getShortName() != null ? seller.getShortName() : seller.getName());

        // 规则：根据 buyerType 设置对应的 counterpartyXxx
        if (buyerType == BuyerType.COMPANY && buyerCompany != null) {
            ledger.setCounterpartyCompany(buyerCompany);
            ledger.setCounterpartyType(CounterpartyType.COMPANY);
            ledger.setCounterpartyName(buyerCompany.getShortName() != null ? buyerCompany.getShortName() : buyerCompany.getName());
        } else if (buyerType == BuyerType.CUSTOMER && buyerCustomer != null) {
            ledger.setCounterpartyCustomer(buyerCustomer);
            ledger.setCounterpartyType(CounterpartyType.CUSTOMER);
            ledger.setCounterpartyName(buyerCustomer.getShortName() != null ? buyerCustomer.getShortName() : buyerCustomer.getName());
        } else if (buyerType == BuyerType.FACTORY && buyerFactory != null) {
            ledger.setCounterpartyFactory(buyerFactory);
            ledger.setCounterpartyType(CounterpartyType.FACTORY);
            ledger.setCounterpartyName(buyerFactory.getName());
        }

        ledger.setProfitType(ProfitType.MATERIAL_EXPORT);
        ledger.setGoodType(GoodType.MATERIAL);
        ledger.setIncomeUsd(incomeUsd);
        ledger.setCostUsd(costUsd);
        ledger.setProfitDate(materialExport.getIsStocked() != null ? LocalDate.now() : null);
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
     * 规则：seller/buyer 从出口单获取
     * </p>
     */
    private List<ShipmentProfitLedger> generateBulkProfitLedgers(BulkShipment shipment) {
        List<ShipmentProfitLedger> ledgers = new ArrayList<>();

        // 规则：从出口单获取业务参数
        var shipmentOrder = findExportOrder(shipment);
        if (shipmentOrder == null) return ledgers;

        // 规则：seller/buyer 从出口单获取
        var seller = shipmentOrder.getSeller();
        var buyerType = shipmentOrder.getBuyerType();
        var buyerCompany = shipmentOrder.getBuyerCompany();
        var customer = shipment.getCustomer();

        // 规则：businessMode 从出口单获取
        var businessMode = shipmentOrder.getBusinessMode();

        // 规则：无业务模式不生成利润账
        if (businessMode == null) return ledgers;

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

        // 规则：生成 A段利润账（EXPORT）- 仅国外成衣走货，且 buyerType=COMPANY
        if (businessMode == BusinessMode.OVERSEAS_BULK_DELIVERY && buyerType == BuyerType.COMPANY && buyerCompany != null) {
            var exportLedger = buildBulkExportLedger(shipment, seller, buyerCompany, businessMode, profitDate, quantity, domesticCostUsd);
            if (exportLedger != null) {
                ledgers.add(exportLedger);
            }
        }

        // 规则：生成 B段利润账（SALES）
        if (customer != null) {
            var owner = businessMode == BusinessMode.OVERSEAS_BULK_DELIVERY ? buyerCompany : seller;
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
     * 规则：从 BulkMaterialCost 获取 MaterialExport
     * <br>
     * 规则：检查 MaterialExport 是否已入利润账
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
            var materialExport = findMaterialExport(receiptItem);
            if (materialExport == null) continue;

            // 规则：检查是否已入账
            if (!materialExport.canProfit()) continue;

            // 规则：检查业务模式（只有国外生产物料出口才生成）
            var shipmentOrder = findExportOrderByMaterialExport(materialExport);
            if (shipmentOrder == null || shipmentOrder.getBusinessMode() != BusinessMode.MATERIAL_EXPORT_FOR_PRODUCTION) continue;

            // 规则：生成物料利润账
            var ledger = buildMaterialProfitLedger(materialExport, receiptItem, shipmentOrder, shipment.getShipDate());
            if (ledger != null) {
                profitLedgerRepository.save(ledger);
                materialExport.markProfitLedgered();
                materialExportRepository.save(materialExport);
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
     * 公式：B段利润 = 成衣出口单价 × 出运数量 − 国外主体所有成本
     * </p>
     */
    private ShipmentProfitLedger buildBulkSalesLedger(BulkShipment shipment, Company owner, Customer customer, BusinessMode businessMode, LocalDate profitDate, Integer quantity, BigDecimal overseasCostUsd) {
        if (owner == null || customer == null) return null;

        // 公式：收入 = 成衣出口单价 × 出运数量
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
     * 公式：集团毛利 = 成衣出口单价 × 出运数量 − 所有成本
     * <br>
     * 规则：归属主体和交易对手为空
     * </p>
     */
    private ShipmentProfitLedger buildBulkMarginLedger(BulkShipment shipment, BusinessMode businessMode, LocalDate profitDate, Integer quantity, BigDecimal allCostUsd) {
        // 公式：收入 = 成衣出口单价 × 出运数量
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
     * 规则：seller/buyer 从出口单获取
     * </p>
     */
    private ShipmentProfitLedger buildMaterialProfitLedger(MaterialExport materialExport, MaterialBatch receiptItem, ExportOrder exportOrder, LocalDate profitDate) {
        // 规则：seller/buyer 从出口单获取
        var seller = exportOrder.getSeller();
        var buyerType = exportOrder.getBuyerType();
        var buyerCompany = exportOrder.getBuyerCompany();
        if (seller == null || buyerType != BuyerType.COMPANY || buyerCompany == null) return null;

        // 公式：收入 = 出口物料报关总价
        var incomeUsd = materialExport.getTotalAmount();
        if (incomeUsd == null || NumberUtil.isLessOrEqual(incomeUsd, BigDecimal.ZERO)) return null;

        // 公式：成本 = 批次结算金额（汇率转换后转USD）
        var costUsd = BigDecimal.ZERO;
        if (receiptItem != null && receiptItem.getSettledAmount() != null) {
            var exchangeRate = materialExport.getExchangeRate();
            if (exchangeRate != null && NumberUtil.isGreater(exchangeRate, BigDecimal.ZERO)) {
                costUsd = receiptItem.getSettledAmount().divide(exchangeRate, 2, RoundingMode.HALF_UP);
            } else {
                costUsd = receiptItem.getSettledAmount();
            }
        }

        var quantity = materialExport.getExportQuantity() != null ? materialExport.getExportQuantity().intValue() : 0;

        var businessMode = exportOrder.getBusinessMode();

        var ledger = new ShipmentProfitLedger();
        ledger.setShipment(null);
        ledger.setMaterialExportId(materialExport.getId());
        ledger.setBusinessMode(businessMode);
        ledger.setOwnerCompany(seller);
        ledger.setOwnerType(OwnerType.COMPANY);
        ledger.setOwnerName(seller.getShortName() != null ? seller.getShortName() : seller.getName());
        ledger.setCounterpartyCompany(buyerCompany);
        ledger.setCounterpartyType(CounterpartyType.COMPANY);
        ledger.setCounterpartyName(buyerCompany.getShortName() != null ? buyerCompany.getShortName() : buyerCompany.getName());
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
     * 查找出口单（成衣）
     */
    private ExportOrder findExportOrder(BulkShipment shipment) {
        var requestId = shipment.getExportOrderId();
        if (requestId == null) return null;
        return shipmentOrderRepository.findById(requestId).orElse(null);
    }

    /**
     * 查找出口单（物料）
     */
    private ExportOrder findExportOrderByMaterialExport(MaterialExport materialExport) {
        var requestId = materialExport.getExportOrderId();
        if (requestId == null) return null;
        return shipmentOrderRepository.findById(requestId).orElse(null);
    }

    /**
     * 查找物料出运记录
     */
    private MaterialExport findMaterialExport(MaterialBatch receiptItem) {
        if (receiptItem == null) return null;
        return receiptItem.getMaterialExport();
    }
}
