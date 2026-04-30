package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCostFreight;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostDetail;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.shared.model.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostFeeType;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedger;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedgerRepository;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedgerType;
import com.motiveschina.erp.domain.financial.material.MaterialIntercompanyBizType;
import com.motiveschina.erp.domain.financial.material.MaterialIntercompanyLedgerTransaction;
import com.motiveschina.erp.domain.financial.material.MaterialIntercompanyLedgerTransactionRepository;
import com.motiveschina.erp.domain.financial.material.MaterialLedgerDirection;
import com.motiveschina.erp.domain.shared.constants.Currency;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.BusinessMode;
import com.motiveschina.erp.domain.shared.model.CounterpartyType;
import com.motiveschina.erp.domain.shared.model.OwnerType;
import com.motiveschina.erp.domain.shared.model.MaterialCategory;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 成本账管理器
 * 定位：跨模块协调层
 */
@Component
@RequiredArgsConstructor
public class CostManager {

    private final ShipmentCostLedgerRepository costLedgerRepository;
    private final BulkShipmentRepository shipmentRepository;
    private final OtherFeeRepository otherFeeRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final MaterialIntercompanyLedgerTransactionRepository intercompanyTransactionRepository;

    /**
     * 生成成本各主体费用明细
     * <p>
     * 规则：成本单生效时按主体分组生成成本账
     * <br>
     * 规则：入账前校验 canCost()，防止重复入账
     * <br>
     * 规则：入账后标记 BulkShipment.isCostLedgered = true
     * <br>
     * 规则：从 DeliveryRequest 获取 businessMode
     * <br>
     * 场景：成本单生效后，为每个出货单生成各主体费用明细用于利润分析
     * <br>
     * 流程：删除旧明细 → 按出货单生成各主体费用明细
     * </p>
     */
    public void generateSummary(BulkShipmentCost cost) {
        AssertionUtils.must(cost != null, "成本单不能为空");

        deleteSummary(cost.getId());

        var shipments = shipmentRepository.findByShipmentCost_Id(cost.getId());

        var rateMap = cost.getRateMap();
        var cnyRate = rateMap.get(Currency.CNY);
        var customsDate = cost.getCustomsDeclarationDate();

        Map<Long, List<BulkMaterialCost>> materialCostsByShipment = cost.getMaterialCosts().stream()
            .filter(mc -> mc.getBulkShipment() != null)
            .collect(Collectors.groupingBy(mc -> mc.getBulkShipment().getId()));

        Map<Long, List<BulkShipmentCostDetail>> shippingDetailsByShipment = cost.getShippingCostDetails().stream()
            .filter(d -> d.getBulkShipment() != null)
            .collect(Collectors.groupingBy(d -> d.getBulkShipment().getId()));

        Map<Long, List<BulkMaterialCostFreight>> freightCostsByShipment = cost.getMaterialCosts().stream()
            .filter(mc -> mc.getBulkShipment() != null && mc.getFreightCosts() != null)
            .flatMap(mc -> mc.getFreightCosts().stream()
                .map(f -> new Object[]{mc.getBulkShipment().getId(), f}))
            .collect(Collectors.groupingBy(arr -> (Long) arr[0],
                Collectors.mapping(arr -> (BulkMaterialCostFreight) arr[1], Collectors.toList())));

        for (var shipment : shipments) {
            // 规则：入账前校验 canCost()，防止重复入账
            AssertionUtils.must(shipment.canCost(), "成衣已入成本账，不能重复入账");

            // 规则：从 DeliveryRequest 获取 businessMode
            var deliveryRequest = shipment.getDeliveryRequestId() != null
                ? deliveryRequestRepository.findById(shipment.getDeliveryRequestId()).orElse(null)
                : null;
            var businessMode = deliveryRequest != null ? deliveryRequest.getBusinessMode() : null;

            buildMaterialCosts(shipment, materialCostsByShipment.getOrDefault(shipment.getId(), List.of()), cnyRate, customsDate, businessMode);
            buildMarkupCosts(shipment, materialCostsByShipment.getOrDefault(shipment.getId(), List.of()), customsDate, businessMode);
            buildProcessingCost(shipment, cnyRate, customsDate, businessMode);
            buildShippingCosts(shipment, shippingDetailsByShipment.getOrDefault(shipment.getId(), List.of()), customsDate, businessMode);
            buildFreightCosts(shipment, freightCostsByShipment.getOrDefault(shipment.getId(), List.of()), customsDate, businessMode);
            buildTaxCost(shipment, customsDate, businessMode);
            buildCommissionCosts(shipment, customsDate, businessMode);

            // 规则：入账后标记 BulkShipment.isCostLedgered = true
            shipment.markCostLedgered();
            shipmentRepository.save(shipment);
        }

        buildOtherFeeCosts(cost, shipments, customsDate);
    }

    /**
     * 删除成本各主体费用明细
     * <p>
     * 场景：成本单撤销时，删除费用明细
     * </p>
     */
    public void deleteSummary(Long costId) {
        costLedgerRepository.deleteByShipmentCostId(costId);
    }

    /**
     * 撤销成衣成本账
     * <p>
     * 场景：成本单撤销时，删除成衣成本账并还原状态
     * <br>
     * 规则：通过 BulkShipment.id 查询成本账
     * <br>
     * 规则：逆向还原 BulkShipment.isCostLedgered = false
     * </p>
     */
    public void revokeCost(Long bulkShipmentId) {
        if (bulkShipmentId == null) return;
        var bulkShipment = shipmentRepository.findById(bulkShipmentId).orElse(null);
        if (bulkShipment == null) return;

        // 规则：状态一致性校验
        AssertionUtils.must(
            Boolean.TRUE.equals(bulkShipment.getIsCostLedgered()),
            "状态不一致，预期已入账"
        );

        // 规则：删除成本账
        costLedgerRepository.deleteByBulkShipmentId(bulkShipmentId);

        // 规则：还原状态
        bulkShipment.clearCostLedgered();
        shipmentRepository.save(bulkShipment);
    }

    /**
     * 构建物料成本账（FABRIC + ACCESSORY）
     * <p>
     * 场景：按公司+供应商+币种+物料类别分组生成面料/辅料成本账
     * <br>
     * 规则：materialCategory=FABRIC → CostType.FABRIC_RAW（外部成本）
     * <br>
     * 规则：materialCategory=ACCESSORY → CostType.ACCESSORY_RAW（外部成本）
     * <br>
     * 规则：counterparty 为 supplier
     * </p>
     */
    private void buildMaterialCosts(BulkShipment shipment, List<BulkMaterialCost> materialCosts, BigDecimal cnyRate, java.time.LocalDate costDate, BusinessMode businessMode) {
        Map<Long, Map<Long, Map<String, List<BulkMaterialCost>>>> byCompanySupplierCurrency = materialCosts.stream()
            .filter(mc -> mc.getCompany() != null && mc.getCurrency() != null)
            .collect(Collectors.groupingBy(
                mc -> mc.getCompany().getId(),
                Collectors.groupingBy(
                    mc -> mc.getSupplier() != null ? mc.getSupplier().getId() : 0L,
                    Collectors.groupingBy(BulkMaterialCost::getCurrency))));

        for (var companyEntry : byCompanySupplierCurrency.entrySet()) {
            var company = materialCosts.stream()
                .filter(mc -> mc.getCompany() != null && mc.getCompany().getId().equals(companyEntry.getKey()))
                .findFirst()
                .map(BulkMaterialCost::getCompany)
                .orElse(null);
            if (company == null) continue;

            var companyName = company.getShortName() != null ? company.getShortName() : company.getName();

            for (var supplierEntry : companyEntry.getValue().entrySet()) {
                var supplierId = supplierEntry.getKey();
                var supplier = supplierId > 0 ? materialCosts.stream()
                    .filter(mc -> mc.getSupplier() != null && mc.getSupplier().getId().equals(supplierId))
                    .findFirst()
                    .map(BulkMaterialCost::getSupplier)
                    .orElse(null) : null;
                var supplierName = supplier != null ? supplier.getName() : null;

                for (var currencyEntry : supplierEntry.getValue().entrySet()) {
                    var currency = currencyEntry.getKey();
                    var items = currencyEntry.getValue();

                    var fabricCosts = items.stream()
                        .filter(mc -> mc.getMaterialCategory() == MaterialCategory.FABRIC)
                        .toList();

                    if (!fabricCosts.isEmpty()) {
                        buildMaterialCategoryCost(shipment, fabricCosts, company, companyName, supplier, supplierName, currency, cnyRate, ShipmentCostLedgerType.FABRIC_RAW, costDate, businessMode);
                    }

                    var accessoryCosts = items.stream()
                        .filter(mc -> mc.getMaterialCategory() == MaterialCategory.ACCESSORY)
                        .toList();

                    if (!accessoryCosts.isEmpty()) {
                        buildMaterialCategoryCost(shipment, accessoryCosts, company, companyName, supplier, supplierName, currency, cnyRate, ShipmentCostLedgerType.ACCESSORY_RAW, costDate, businessMode);
                    }
                }
            }
        }
    }

    /**
     * 构建物料类别成本账
     * <p>
     * 场景：FABRIC 或 ACCESSORY 成本账生成
     * <br>
     * 公式：金额汇总 = Σ(consumeAmount)
     * <br>
     * 公式：USD金额 = 人民币扣税转USD 或 非人民币直接转USD
     * <br>
     * 规则：ownerType = COMPANY
     * <br>
     * 规则：counterpartyType = SUPPLIER
     * <br>
     * 规则：写入 businessMode
     * </p>
     */
    private void buildMaterialCategoryCost(BulkShipment shipment, List<BulkMaterialCost> costs, com.motiveschina.erp.domain.sys.company.Company company, String companyName, com.motiveschina.erp.domain.sys.partner.Supplier supplier, String supplierName, String currency, BigDecimal cnyRate, ShipmentCostLedgerType costType, java.time.LocalDate costDate, BusinessMode businessMode) {
        var totalAmount = costs.stream()
            .map(mc -> mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (NumberUtil.isLessOrEqual(totalAmount, BigDecimal.ZERO)) return;

        var taxRate = costs.stream()
            .filter(mc -> mc.getTaxRate() != null)
            .findFirst()
            .map(BulkMaterialCost::getTaxRate)
            .orElse(BigDecimal.ZERO);

        var amountUsd = calculateAmountUsd(totalAmount, currency, taxRate, cnyRate);
        var amountRmbWithoutTax = calculateRmbWithoutTax(totalAmount, currency, taxRate);
        var amountRmbWithTax = calculateRmbWithTax(totalAmount, currency);
        var quantity = shipment.getShipQuantity() != null ? shipment.getShipQuantity() : 0;

        var cost = new ShipmentCostLedger();
        cost.setShipment(shipment);
        cost.setBusinessMode(businessMode);
        cost.setOwnerCompany(company);
        cost.setOwnerType(OwnerType.COMPANY);
        cost.setIsOverseas(company.getIsOverseas());
        cost.setCounterpartySupplier(supplier);
        cost.setCounterpartyType(supplier != null ? CounterpartyType.SUPPLIER : null);
        cost.setCostType(costType);
        cost.setGoodType(DeliveryGoodType.BULK);
        cost.setAmount(totalAmount);
        cost.setAmountUsd(amountUsd);
        cost.setAmountRmbWithoutTax(amountRmbWithoutTax);
        cost.setAmountRmbWithTax(amountRmbWithTax);
        cost.setCurrency(currency);
        cost.setCostDate(costDate);
        cost.setQuantity(quantity);
        costLedgerRepository.save(cost);
    }

    /**
     * 构建加工费成本账
     * <p>
     * 场景：出货单存在结算公司和加工费时生成
     * <br>
     * 规则：加工费存在才生成费用明细
     * <br>
     * 规则：paymentFactory 存在时 ownerType = COMPANY, counterpartyType = FACTORY
     * <br>
     * 规则：paymentFactory 不存在时 ownerType = COMPANY, counterparty 为空
     * <br>
     * 公式：USD金额 = 人民币扣税转USD，非人民币直接转USD
     * <br>
     * 规则：写入 businessMode
     * </p>
     */
    private void buildProcessingCost(BulkShipment shipment, BigDecimal cnyRate, java.time.LocalDate costDate, BusinessMode businessMode) {
        if (shipment.getSettlementCompany() == null || shipment.getProcessingCost() == null) return;

        var company = shipment.getSettlementCompany();
        var companyName = company.getShortName() != null ? company.getShortName() : company.getName();
        var currency = shipment.getProductionSchedule() != null
            ? shipment.getProductionSchedule().getCurrency() : null;
        var processingTaxRate = shipment.getProductionSchedule() != null
            && shipment.getProductionSchedule().getContract() != null
            ? shipment.getProductionSchedule().getContract().getTaxRate() : BigDecimal.ZERO;
        var amount = shipment.getProcessingCost();
        var paymentFactory = shipment.getPaymentFactory();
        var paymentFactoryName = paymentFactory != null ? paymentFactory.getName() : null;
        var quantity = shipment.getShipQuantity() != null ? shipment.getShipQuantity() : 0;

        var amountUsd = calculateAmountUsd(amount, currency, processingTaxRate, cnyRate);
        var amountRmbWithoutTax = calculateRmbWithoutTax(amount, currency, processingTaxRate);
        var amountRmbWithTax = calculateRmbWithTax(amount, currency);

        var cost = new ShipmentCostLedger();
        cost.setShipment(shipment);
        cost.setBusinessMode(businessMode);
        cost.setOwnerCompany(company);
        cost.setOwnerType(OwnerType.COMPANY);
        cost.setIsOverseas(company.getIsOverseas());
        cost.setCounterpartyFactory(paymentFactory);
        cost.setCounterpartyType(paymentFactory != null ? CounterpartyType.FACTORY : null);
        cost.setCostType(ShipmentCostLedgerType.PROCESSING_RAW);
        cost.setGoodType(DeliveryGoodType.BULK);
        cost.setAmount(amount);
        cost.setAmountUsd(amountUsd);
        cost.setAmountRmbWithoutTax(amountRmbWithoutTax);
        cost.setAmountRmbWithTax(amountRmbWithTax);
        cost.setCurrency(currency);
        cost.setCostDate(costDate);
        cost.setQuantity(quantity);
        costLedgerRepository.save(cost);
    }

    /**
     * 构建大货船务费成本账
     * <p>
     * 场景：按 payer + feeTypeCate + currency 分组生成船务费成本账
     * <br>
     * 规则：费用承担方为国外主体时费用归属国外
     * <br>
     * 规则：费用承担方为国内主体时费用归属国内
     * <br>
     * 规则：payer 为费用承担方
     * <br>
     * 规则：ownerType = COMPANY
     * <br>
     * 规则：写入 businessMode
     * </p>
     */
    private void buildShippingCosts(BulkShipment shipment, List<BulkShipmentCostDetail> shippingDetails, java.time.LocalDate costDate, BusinessMode businessMode) {
        Map<Long, Map<String, Map<String, List<BulkShipmentCostDetail>>>> shippingByPayerCateCurrency = shippingDetails.stream()
            .filter(d -> d.getPayer() != null && d.getFeeType() != null && d.getCurrency() != null)
            .collect(Collectors.groupingBy(
                BulkShipmentCostDetail::getPayerId,
                Collectors.groupingBy(
                    BulkShipmentCostDetail::getFeeType,
                    Collectors.groupingBy(BulkShipmentCostDetail::getCurrency))));

        var quantity = shipment.getShipQuantity() != null ? shipment.getShipQuantity() : 0;

        for (var payerEntry : shippingByPayerCateCurrency.entrySet()) {
            var payerId = payerEntry.getKey();

            var payer = shippingDetails.stream()
                .filter(d -> d.getPayer() != null && d.getPayer().getId().equals(payerId))
                .findFirst()
                .map(BulkShipmentCostDetail::getPayer)
                .orElse(null);
            if (payer == null) continue;

            var payerName = payer.getShortName() != null ? payer.getShortName() : payer.getName();

            for (var cateEntry : payerEntry.getValue().entrySet()) {
                var feeTypeCateStr = cateEntry.getKey();
                var feeTypeCate = parseFeeTypeCate(feeTypeCateStr);

                for (var currencyEntry : cateEntry.getValue().entrySet()) {
                    var currency = currencyEntry.getKey();
                    var details = currencyEntry.getValue();

                    var originalAmount = details.stream()
                        .map(d -> d.getShippingCostOriginal() != null ? d.getShippingCostOriginal() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                    var amountUsd = details.stream()
                        .map(d -> d.getShippingCostUsd() != null ? d.getShippingCostUsd() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                    if (NumberUtil.equals(originalAmount, BigDecimal.ZERO) && NumberUtil.equals(amountUsd, BigDecimal.ZERO)) continue;

                    var cost = new ShipmentCostLedger();
                    cost.setShipment(shipment);
                    cost.setBusinessMode(businessMode);
                    cost.setOwnerCompany(payer);
                    cost.setOwnerType(OwnerType.COMPANY);
                    cost.setIsOverseas(payer.getIsOverseas());
                    cost.setCostType(ShipmentCostLedgerType.SHIPPING);
                    cost.setFeeType(feeTypeCate);
                    cost.setGoodType(DeliveryGoodType.BULK);
                    cost.setAmount(originalAmount);
                    cost.setAmountUsd(amountUsd);

                    if (Currency.isRmb(currency)) {
                        cost.setAmountRmbWithoutTax(originalAmount);
                        cost.setAmountRmbWithTax(originalAmount);
                    } else {
                        cost.setAmountRmbWithoutTax(BigDecimal.ZERO);
                        cost.setAmountRmbWithTax(BigDecimal.ZERO);
                    }

                    cost.setCurrency(currency);
                    cost.setCostDate(costDate);
                    cost.setQuantity(quantity);
                    costLedgerRepository.save(cost);
                }
            }
        }
    }

    /**
     * 构建物料出运船务费成本账
     * <p>
     * 场景：按 payer + feeTypeCate + currency 分组生成物料出运船务费成本账
     * <br>
     * 规则：goodType = MATERIAL
     * <br>
     * 规则：ownerType = COMPANY
     * <br>
     * 规则：写入 businessMode
     * </p>
     */
    private void buildFreightCosts(BulkShipment shipment, List<BulkMaterialCostFreight> freightCosts, java.time.LocalDate costDate, BusinessMode businessMode) {
        if (freightCosts == null || freightCosts.isEmpty()) return;

        Map<Long, Map<ShipmentCostFeeType, Map<String, List<BulkMaterialCostFreight>>>> freightByPayerCateCurrency = freightCosts.stream()
            .filter(f -> f.getPayer() != null && f.getFeeTypeCate() != null && f.getCurrency() != null)
            .collect(Collectors.groupingBy(
                BulkMaterialCostFreight::getPayerId,
                Collectors.groupingBy(
                    BulkMaterialCostFreight::getFeeTypeCate,
                    Collectors.groupingBy(BulkMaterialCostFreight::getCurrency))));

        var quantity = shipment.getShipQuantity() != null ? shipment.getShipQuantity() : 0;

        for (var payerEntry : freightByPayerCateCurrency.entrySet()) {
            var payerId = payerEntry.getKey();

            var payer = freightCosts.stream()
                .filter(f -> f.getPayer() != null && f.getPayer().getId().equals(payerId))
                .findFirst()
                .map(BulkMaterialCostFreight::getPayer)
                .orElse(null);
            if (payer == null) continue;

            var payerName = payer.getShortName() != null ? payer.getShortName() : payer.getName();

            for (var cateEntry : payerEntry.getValue().entrySet()) {
                var feeTypeCate = cateEntry.getKey();

                for (var currencyEntry : cateEntry.getValue().entrySet()) {
                    var currency = currencyEntry.getKey();
                    var items = currencyEntry.getValue();

                    var originalAmount = items.stream()
                        .map(f -> f.getAllocatedAmountOriginal() != null ? f.getAllocatedAmountOriginal() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                    var amountUsd = items.stream()
                        .map(f -> f.getAllocatedAmountUsd() != null ? f.getAllocatedAmountUsd() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                    if (NumberUtil.equals(originalAmount, BigDecimal.ZERO) && NumberUtil.equals(amountUsd, BigDecimal.ZERO)) continue;

                    var cost = new ShipmentCostLedger();
                    cost.setShipment(shipment);
                    cost.setBusinessMode(businessMode);
                    cost.setOwnerCompany(payer);
                    cost.setOwnerType(OwnerType.COMPANY);
                    cost.setIsOverseas(payer.getIsOverseas());
                    cost.setCostType(ShipmentCostLedgerType.SHIPPING);
                    cost.setFeeType(feeTypeCate);
                    cost.setGoodType(DeliveryGoodType.MATERIAL);
                    cost.setAmount(originalAmount);
                    cost.setAmountUsd(amountUsd);

                    if (Currency.isRmb(currency)) {
                        cost.setAmountRmbWithoutTax(originalAmount);
                        cost.setAmountRmbWithTax(originalAmount);
                    } else {
                        cost.setAmountRmbWithoutTax(BigDecimal.ZERO);
                        cost.setAmountRmbWithTax(BigDecimal.ZERO);
                    }

                    cost.setCurrency(currency);
                    cost.setCostDate(costDate);
                    cost.setQuantity(quantity);
                    costLedgerRepository.save(cost);
                }
            }
        }
    }

    /**
     * 构建税金成本账
     * <p>
     * 场景：出货单存在分摊税金时生成
     * <br>
     * 规则：allocatedTaxCostUsd 存在才生成税金成本账
     * <br>
     * 规则：归属主体为 settlementCompany
     * <br>
     * 规则：ownerType = COMPANY
     * <br>
     * 规则：写入 businessMode
     * </p>
     */
    private void buildTaxCost(BulkShipment shipment, java.time.LocalDate costDate, BusinessMode businessMode) {
        if (shipment.getSettlementCompany() == null) return;
        if (shipment.getAllocatedTaxCostUsd() == null || NumberUtil.isLessOrEqual(shipment.getAllocatedTaxCostUsd(), BigDecimal.ZERO)) return;

        var company = shipment.getSettlementCompany();
        var companyName = company.getShortName() != null ? company.getShortName() : company.getName();
        var amountUsd = shipment.getAllocatedTaxCostUsd();
        var quantity = shipment.getShipQuantity() != null ? shipment.getShipQuantity() : 0;

        var cost = new ShipmentCostLedger();
        cost.setShipment(shipment);
        cost.setBusinessMode(businessMode);
        cost.setOwnerCompany(company);
        cost.setOwnerType(OwnerType.COMPANY);
        cost.setIsOverseas(company.getIsOverseas());
        cost.setCostType(ShipmentCostLedgerType.TAX);
        cost.setGoodType(DeliveryGoodType.BULK);
        cost.setAmount(amountUsd);
        cost.setAmountUsd(amountUsd);
        cost.setAmountRmbWithoutTax(BigDecimal.ZERO);
        cost.setAmountRmbWithTax(BigDecimal.ZERO);
        cost.setCurrency(Currency.USD);
        cost.setCostDate(costDate);
        cost.setQuantity(quantity);
        costLedgerRepository.save(cost);
    }

    /**
     * 构建佣金成本账
     * <p>
     * 场景：出货单存在分摊佣金时生成
     * <br>
     * 规则：commissionCost1Usd/commissionCost2Usd 存在才生成佣金成本账
     * <br>
     * 规则：归属主体为 settlementCompany
     * <br>
     * 规则：ownerType = COMPANY
     * <br>
     * 规则：写入 businessMode
     * </p>
     */
    private void buildCommissionCosts(BulkShipment shipment, java.time.LocalDate costDate, BusinessMode businessMode) {
        if (shipment.getSettlementCompany() == null) return;

        var company = shipment.getSettlementCompany();
        var companyName = company.getShortName() != null ? company.getShortName() : company.getName();
        var quantity = shipment.getShipQuantity() != null ? shipment.getShipQuantity() : 0;

        if (shipment.getCommissionCost1Usd() != null && NumberUtil.isGreater(shipment.getCommissionCost1Usd(), BigDecimal.ZERO)) {
            var cost = new ShipmentCostLedger();
            cost.setShipment(shipment);
            cost.setBusinessMode(businessMode);
            cost.setOwnerCompany(company);
            cost.setOwnerType(OwnerType.COMPANY);
            cost.setIsOverseas(company.getIsOverseas());
            cost.setCostType(ShipmentCostLedgerType.COMMISSION);
            cost.setGoodType(DeliveryGoodType.BULK);
            cost.setAmount(shipment.getCommissionCost1Usd());
            cost.setAmountUsd(shipment.getCommissionCost1Usd());
            cost.setAmountRmbWithoutTax(BigDecimal.ZERO);
            cost.setAmountRmbWithTax(BigDecimal.ZERO);
            cost.setCurrency(Currency.USD);
            cost.setCostDate(costDate);
            cost.setQuantity(quantity);
            costLedgerRepository.save(cost);
        }

        if (shipment.getCommissionCost2Usd() != null && NumberUtil.isGreater(shipment.getCommissionCost2Usd(), BigDecimal.ZERO)) {
            var cost = new ShipmentCostLedger();
            cost.setShipment(shipment);
            cost.setBusinessMode(businessMode);
            cost.setOwnerCompany(company);
            cost.setOwnerType(OwnerType.COMPANY);
            cost.setIsOverseas(company.getIsOverseas());
            cost.setCostType(ShipmentCostLedgerType.COMMISSION);
            cost.setGoodType(DeliveryGoodType.BULK);
            cost.setAmount(shipment.getCommissionCost2Usd());
            cost.setAmountUsd(shipment.getCommissionCost2Usd());
            cost.setAmountRmbWithoutTax(BigDecimal.ZERO);
            cost.setAmountRmbWithTax(BigDecimal.ZERO);
            cost.setCurrency(Currency.USD);
            cost.setCostDate(costDate);
            cost.setQuantity(quantity);
            costLedgerRepository.save(cost);
        }
    }

    /**
     * 构建其他费用成本账（检品费 + 其他）
     * <p>
     * 场景：成本单关联的 OtherFee 存在时生成
     * <br>
     * 规则：feeType 为检品类目 → CostType.INSPECTION
     * <br>
     * 规则：feeType 为其他类目 → CostType.OTHER
     * <br>
     * 规则：归属主体为 payerCompany
     * <br>
     * 规则：ownerType = COMPANY
     * </p>
     */
    private void buildOtherFeeCosts(BulkShipmentCost cost, List<BulkShipment> shipments, java.time.LocalDate costDate) {
        var otherFees = otherFeeRepository.findByCostId(cost.getId());
        if (otherFees.isEmpty()) return;

        for (var otherFee : otherFees) {
            if (otherFee.getPayerCompany() == null) continue;
            if (otherFee.getAmount() == null || NumberUtil.isLessOrEqual(otherFee.getAmount(), BigDecimal.ZERO)) continue;

            var payerCompany = otherFee.getPayerCompany();
            var payerCompanyName = payerCompany.getShortName() != null ? payerCompany.getShortName() : payerCompany.getName();
            var feeType = otherFee.getFeeType();
            var costType = isInspectionFeeType(feeType) ? ShipmentCostLedgerType.INSPECTION : ShipmentCostLedgerType.OTHER;
            var quantity = cost.getTotalShipQuantity() != null ? cost.getTotalShipQuantity() : 0;

            var costLedger = new ShipmentCostLedger();
            costLedger.setOwnerCompany(payerCompany);
            costLedger.setOwnerType(OwnerType.COMPANY);
            costLedger.setIsOverseas(payerCompany.getIsOverseas());
            costLedger.setCostType(costType);
            costLedger.setGoodType(DeliveryGoodType.BULK);
            costLedger.setAmount(otherFee.getAmount());
            costLedger.setAmountUsd(otherFee.getAmount());
            costLedger.setAmountRmbWithoutTax(BigDecimal.ZERO);
            costLedger.setAmountRmbWithTax(BigDecimal.ZERO);
            costLedger.setCurrency(otherFee.getCurrency() != null ? otherFee.getCurrency() : Currency.USD);
            costLedger.setCostDate(costDate);
            costLedger.setQuantity(quantity);
            costLedgerRepository.save(costLedger);
        }
    }

    /**
     * 判断是否为检品费类目
     * <p>
     * 规则：检品类目包括 INSPECTION/检品/检品费
     * </p>
     */
    private boolean isInspectionFeeType(String feeType) {
        if (feeType == null) return false;
        return feeType.contains("检品") || feeType.equalsIgnoreCase("INSPECTION");
    }

    /**
     * 解析费用细类（兼容中文历史数据）
     * <p>
     * 规则：优先尝试英文枚举值，失败则映射中文值
     * </p>
     */
    private ShipmentCostFeeType parseFeeTypeCate(String feeTypeCateStr) {
        if (feeTypeCateStr == null) return null;
        try {
            return ShipmentCostFeeType.valueOf(feeTypeCateStr);
        } catch (IllegalArgumentException e) {
            // 兼容历史中文数据
            return switch (feeTypeCateStr) {
                case "运费" -> ShipmentCostFeeType.FREIGHT;
                case "启运港费用" -> ShipmentCostFeeType.ORIGIN_PORT_FEE;
                case "目的港费用" -> ShipmentCostFeeType.DEST_PORT_FEE;
                default -> null;
            };
        }
    }

    /**
     * 计算USD金额
     * <p>
     * 公式：USD金额 = 人民币扣税转USD 或 非人民币直接转USD
     * <br>
     * 规则：人民币扣税转USD，非人民币直接转USD
     * </p>
     */
    private BigDecimal calculateAmountUsd(BigDecimal amount, String currency, BigDecimal taxRate, BigDecimal rate) {
        if (NumberUtil.equals(amount, BigDecimal.ZERO)) return BigDecimal.ZERO;

        if (Currency.USD.equals(currency)) {
            return amount;
        }

        if (Currency.isRmb(currency)) {
            BigDecimal amountWithoutTax;
            if (NumberUtil.isGreater(taxRate, BigDecimal.ZERO)) {
                // 公式：不含税金额 = 含税金额 / (1 + 税率/100)
                var divisor = NumberUtil.add(BigDecimal.ONE, NumberUtil.div(taxRate, BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
                amountWithoutTax = NumberUtil.div(amount, divisor, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            } else {
                amountWithoutTax = amount;
            }
            // 公式：USD金额 = 不含税金额 / 汇率
            return NumberUtil.isGreater(rate, BigDecimal.ZERO)
                ? NumberUtil.div(amountWithoutTax, rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        }

        // 规则：非人民币直接转USD
        return NumberUtil.isGreater(rate, BigDecimal.ZERO)
            ? NumberUtil.div(amount, rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;
    }

    /**
     * 计算人民币不含税金额
     * <p>
     * 公式：不含税金额 = 含税金额 / (1 + 税率)
     * </p>
     */
    private BigDecimal calculateRmbWithoutTax(BigDecimal amount, String currency, BigDecimal taxRate) {
        if (NumberUtil.equals(amount, BigDecimal.ZERO)) return BigDecimal.ZERO;
        if (!Currency.isRmb(currency)) return BigDecimal.ZERO;

        if (NumberUtil.isGreater(taxRate, BigDecimal.ZERO)) {
            // 公式：不含税金额 = 含税金额 / (1 + 税率/100)
            var divisor = NumberUtil.add(BigDecimal.ONE, NumberUtil.div(taxRate, BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
            return NumberUtil.div(amount, divisor, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        }
        return amount;
    }

    /**
     * 计算人民币含税金额
     * <p>
     * 规则：人民币含税金额等于原币金额
     * </p>
     */
    private BigDecimal calculateRmbWithTax(BigDecimal amount, String currency) {
        if (NumberUtil.equals(amount, BigDecimal.ZERO)) return BigDecimal.ZERO;
        if (!Currency.isRmb(currency)) return BigDecimal.ZERO;
        return amount;
    }

    /**
     * 构建加价成本账（FABRIC_MARKUP + ACCESSORY_MARKUP）
     * <p>
     * 场景：成本单生效时，从 MaterialIntercompanyLedgerTransaction 查询 BULK_SHIPMENT 出账的 markupAmount
     * <br>
     * 规则：按 buyer + materialCategory + currency 分组汇总
     * <br>
     * 规则：归属主体为 ledger.buyer（买方，国外主体）
     * <br>
     * 规则：币种同 ledger.currency
     * <br>
     * 公式：markupAmount汇总 = Σ(Transaction.markupAmount)
     * </p>
     */
    private void buildMarkupCosts(BulkShipment shipment, List<BulkMaterialCost> materialCosts, java.time.LocalDate costDate, BusinessMode businessMode) {
        var costIds = materialCosts.stream()
            .filter(mc -> mc.getId() != null)
            .map(BulkMaterialCost::getId)
            .toList();

        if (costIds.isEmpty()) return;

        var transactions = intercompanyTransactionRepository.findBulkShipmentOutTransactions(
            MaterialIntercompanyBizType.BULK_SHIPMENT,
            MaterialLedgerDirection.OUT,
            costIds
        );

        if (transactions.isEmpty()) return;

        Map<Long, Map<MaterialCategory, Map<String, List<MaterialIntercompanyLedgerTransaction>>>> grouped = transactions.stream()
            .filter(tx -> tx.getLedger() != null)
            .filter(tx -> tx.getLedger().getBuyer() != null)
            .filter(tx -> tx.getLedger().getMaterial() != null)
            .filter(tx -> tx.getLedger().getMaterial().getCategory() != null)
            .collect(Collectors.groupingBy(
                tx -> tx.getLedger().getBuyer().getId(),
                Collectors.groupingBy(
                    tx -> tx.getLedger().getMaterial().getCategory(),
                    Collectors.groupingBy(tx -> tx.getLedger().getCurrency())
                )
            ));

        var quantity = shipment.getShipQuantity() != null ? shipment.getShipQuantity() : 0;

        for (var buyerEntry : grouped.entrySet()) {
            var buyer = transactions.stream()
                .filter(tx -> tx.getLedger().getBuyer() != null && tx.getLedger().getBuyer().getId().equals(buyerEntry.getKey()))
                .findFirst()
                .map(tx -> tx.getLedger().getBuyer())
                .orElse(null);
            if (buyer == null) continue;

            for (var categoryEntry : buyerEntry.getValue().entrySet()) {
                var materialCategory = categoryEntry.getKey();
                var costType = materialCategory == MaterialCategory.FABRIC
                    ? ShipmentCostLedgerType.FABRIC_MARKUP
                    : ShipmentCostLedgerType.ACCESSORY_MARKUP;

                for (var currencyEntry : categoryEntry.getValue().entrySet()) {
                    var currency = currencyEntry.getKey();
                    var txs = currencyEntry.getValue();

                    var markupAmount = txs.stream()
                        .map(tx -> tx.getMarkupAmount() != null ? tx.getMarkupAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                    if (NumberUtil.isLessOrEqual(markupAmount, BigDecimal.ZERO)) continue;

                    var cost = new ShipmentCostLedger();
                    cost.setShipment(shipment);
                    cost.setBusinessMode(businessMode);
                    cost.setOwnerCompany(buyer);
                    cost.setOwnerType(OwnerType.COMPANY);
                    cost.setIsOverseas(buyer.getIsOverseas());
                    cost.setCostType(costType);
                    cost.setGoodType(DeliveryGoodType.MATERIAL);
                    cost.setAmount(markupAmount);
                    cost.setAmountUsd(Currency.USD.equals(currency) ? markupAmount : BigDecimal.ZERO);
                    cost.setAmountRmbWithoutTax(Currency.isRmb(currency) ? markupAmount : BigDecimal.ZERO);
                    cost.setAmountRmbWithTax(Currency.isRmb(currency) ? markupAmount : BigDecimal.ZERO);
                    cost.setCurrency(currency);
                    cost.setCostDate(costDate);
                    cost.setQuantity(quantity);
                    costLedgerRepository.save(cost);
                }
            }
        }
    }
}
