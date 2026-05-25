package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleStatus;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrder;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateList;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateProvider;
import com.motiveschina.erp.domain.sys.profit.ProfitRate;
import com.motiveschina.erp.domain.sys.profit.ProfitRateRepository;
import com.motiveschina.erp.domain.sys.tax.TariffRateList;
import com.motiveschina.erp.domain.sys.tax.TariffRateeProvider;
import com.motiveschina.erp.domain.core.model.CustomsProgress;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.AmountUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

/**
 * 价格计算器
 * <p>
 * 负责：报关所需的成本单价、清关单价、报关单价、关税的计算
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>公式：基础单价 = 开票单价 > 0 ? 开票单价 : 合同单价</li>
 *   <li>公式：物料成本单价 = 基础单价 ÷ (1 + 合同税率/100)（去税）</li>
 *   <li>公式：清关单价（美元） = 成本单价（原币） ÷ 汇率</li>
 *   <li>公式：报关单价（美元） = 成本单价（原币） ÷ 汇率 ÷ 成本率</li>
 *   <li>公式：成本单价（美元）= 物料成本（美元）+ 加工费（美元）</li>
 *   <li>公式：物料成本（美元/件）= Σ(单价去税 × 单耗 ÷ 转换率 ÷ 汇率)</li>
 *   <li>公式：关税税率 = Σ(tariffRate.rate)</li>
 *   <li>公式：关税税金 = 清关单价 × 出运数量 × 关税税率</li>
 *   <li>规则：开票单价优先，合同单价兜底</li>
 *   <li>规则：物料出运必须关联采购合同；合同税率为空或零时不去税</li>
 *   <li>规则：加工费只用排产单价（预估场景无发票）</li>
 *   <li>规则：大货物料成本只计算合同生效的采购计划</li>
 * </ul>
 *
 * <h3>方法结构</h3>
 * <ul>
 *   <li>recalculateAllPricesForShipmentOrder：唯一公共入口，获取利润率+关税税率表+汇率列表，下发到 private 方法</li>
 *   <li>findExchangeRate：获取汇率列表（物料币种 + 加工费币种）</li>
 *   <li>findProfitRate：获取利润率配置（只依赖 ShipmentOrder）</li>
 *   <li>findTariffRateList：获取关税税率表（只依赖 ShipmentOrder）</li>
 *   <li>calculateBulkShipmentAllPrices：计算大货出货单所有价格（接收已获取的数据）</li>
 *   <li>calculateMaterialShipmentAllPrices：计算物料出运所有价格（接收已获取的数据+汇率列表）</li>
 * </ul>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>ShipmentOrder 保存 → recalculateAllPricesForShipmentOrder</li>
 *   <li>添加出货单 → recalculateAllPricesForShipmentOrder</li>
 *   <li>手动触发重算 → recalculateAllPricesForShipmentOrder</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class PriceCalculator {

    private final ProfitRateRepository profitRateRepository;
    private final PurchaseScheduleRepository purchaseScheduleRepository;
    private final TariffRateeProvider tariffRateeProvider;
    private final ExchangeRateProvider exchangeRateProvider;

    /**
     * 重新计算出运委托下所有出货单的完整价格
     * <p>
     * 场景：ShipmentOrder 保存、添加出货单、手动触发重算
     * <br>
     * 业务含义：获取利润率+关税税率表+汇率列表，遍历所有出货单计算完整价格
     * </p>
     */
    public void recalculateAllPricesForShipmentOrder(ShipmentOrder order, List<BulkShipment> bulkShipments, List<MaterialShipment> materialShipments) {
        if (order == null) return;
        
        // 规则：只有 needCustoms=true 才需要计算价格
        if (!Boolean.TRUE.equals(order.getNeedCustoms())) return;
        
        // 规则：报关日期为空时不计算（等待后续填写）
        if (order.getCustomsDate() == null) return;

        // 1. 获取汇率列表（物料币种 + 加工费币种）
        var exchangeRateList = findExchangeRate(order, bulkShipments, materialShipments);

        // 2. 获取利润率（只查询一次）
        var profitRate = findProfitRate(order);

        // 3. 获取关税税率表（只查询一次）
        var taxRateList = findTariffRateList(order);

        // 4. 遍历大货出货单，计算完整价格
        for (var shipment : bulkShipments) {
            calculateBulkShipmentAllPrices(shipment, profitRate, taxRateList, exchangeRateList);
        }

        // 5. 遍历物料出运，计算完整价格
        for (var shipment : materialShipments) {
            calculateMaterialShipmentAllPrices(shipment, profitRate, taxRateList, exchangeRateList);
        }
    }

    /**
     * 查找汇率列表
     * <p>
     * 公式：根据报关日期和物料采购合同币种 + 加工费币种查找汇率
     * <br>
     * 规则：报关日期为空时返回空列表
     * <br>
     * 规则：USD 币种自动返回汇率 1（在 ExchangeRateList.get() 中处理）
     * </p>
     */
    private ExchangeRateList findExchangeRate(ShipmentOrder order,
                                              List<BulkShipment> bulkShipments,
                                              List<MaterialShipment> materialShipments) {

        if (order == null || order.getCustomsDate() == null) return ExchangeRateList.empty();

        Set<String> currencies = new HashSet<>();

        // 物料成本币种（MaterialShipment）
        materialShipments.stream()
            .map(s -> s.getPurchaseOrder() != null ? s.getPurchaseOrder().getCurrency() : null)
            .filter(Objects::nonNull)
            .forEach(currencies::add);

        // 物料成本币种（BulkShipment → PurchaseSchedule）
        bulkShipments.stream()
            .map(BulkShipment::getBulkOrder)
            .filter(Objects::nonNull)
            .map(bulkOrder -> purchaseScheduleRepository.findByBulkOrder_IdAndStatus(bulkOrder.getId(), PurchaseScheduleStatus.CONTRACT_EFFECTIVE))
            .filter(Objects::nonNull)
            .flatMap(List::stream)
            .map(PurchaseSchedule::getCurrency)
            .filter(Objects::nonNull)
            .forEach(currencies::add);

        // 加工费币种
        bulkShipments.stream()
            .map(s -> s.getProductionSchedule() != null ? s.getProductionSchedule().getCurrency() : null)
            .filter(Objects::nonNull)
            .forEach(currencies::add);

        return exchangeRateProvider.get(order.getCustomsDate(), currencies);
    }

    /**
     * 查找利润率配置
     * <p>
     * 公式：根据客户、报关日期、货物类型查找利润率
     * <br>
     * 规则：报关日期为空时返回 null
     * </p>
     */
    private ProfitRate findProfitRate(ShipmentOrder order) {
        if (order == null) return null;
        if (order.getCustomsDate() == null) return null;
        if (order.getCustomer() == null) return null;
        if (order.getGoodType() == null) return null;

        return profitRateRepository
            .findByCustomerIdAndEffectiveDateAndGoodType(order.getCustomer().getId(), order.getCustomsDate(), order.getGoodType())
            .orElse(null);
    }

    /**
     * 查找关税税率表
     * <p>
     * 公式：根据报关日期和目的港查找关税税率
     * <br>
     * 规则：目的港为空时返回 null
     * </p>
     */
    private TariffRateList findTariffRateList(ShipmentOrder order) {
        if (order == null || StringUtils.isBlank(order.getDestinationCountry())) return null;
        var businessDate = order.getCustomsDate() != null ? order.getCustomsDate() : LocalDate.now();
        return tariffRateeProvider.get(businessDate, order.getDestinationCountry());
    }

    /**
     * 计算大货出货单的所有价格
     * <p>
     * 业务含义：计算成本单价、清关单价、报关单价、关税税率、关税税金
     * <br>
     * 规则：使用传入的利润率、关税税率表、汇率列表计算
     * </p>
     */
    private void calculateBulkShipmentAllPrices(BulkShipment shipment,
                                                ProfitRate profitRate,
                                                TariffRateList taxRateList,
                                                ExchangeRateList exchangeRateList) {

        AssertionUtils.mustNotNull(shipment, "出货单不能为空");

        // 1. 计算成本单价
        var baseCostUnitPrice = calculateBulkShipmentCostUnitPrice(shipment);
        if (baseCostUnitPrice == null) {
            var productionSchedule = shipment.getProductionSchedule();
            if (productionSchedule == null) {
                baseCostUnitPrice = BigDecimal.ZERO;
            } else {
                baseCostUnitPrice = calculateBulkShipmentEstimatedCostUnitPrice(shipment, productionSchedule, exchangeRateList);
            }
        }

        // 公式：成本单价 = 基础成本单价（运输成本不计入成本单价）
        shipment.setCostUnitPrice(baseCostUnitPrice);
        shipment.setClearanceUnitPrice(baseCostUnitPrice);

        // 2. 使用利润率计算报关单价
        if (profitRate == null || profitRate.getCostRate() == null || NumberUtil.isLessOrEqual(profitRate.getCostRate(), BigDecimal.ZERO)) {
            shipment.setCustomsUnitPrice(null);
            shipment.setCostRate(null);
            shipment.setProfitRateId(null);
        } else {
            var costRate = profitRate.getCostRate();
            shipment.setCostRate(costRate);
            shipment.setProfitRateId(profitRate.getId());
            // 公式：报关单价 = 成本单价 ÷ 成本率
            if (NumberUtil.isGreater(baseCostUnitPrice, BigDecimal.ZERO)) {
                shipment.setCustomsUnitPrice(baseCostUnitPrice.divide(costRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
            }
        }

        // 3. 使用关税税率表计算关税
        if (taxRateList != null && NumberUtil.isGreater(shipment.getClearanceUnitPrice(), BigDecimal.ZERO)
            && shipment.getShipQuantity() != null && shipment.getShipQuantity() > 0) {
            shipment.setTariffRate(taxRateList.getTotalRate());
            // 公式：税金 = 清关单价 × 出运数量 × 总税率
            var amount = shipment.getClearanceUnitPrice().multiply(BigDecimal.valueOf(shipment.getShipQuantity()));
            shipment.setTariffAmount(taxRateList.calculateTaxAmount(amount));
        }
    }

    /**
     * 计算物料出运的所有价格
     * <p>
     * 业务含义：计算成本单价、清关单价、报关单价、关税税率
     * <br>
     * 规则：使用传入的利润率、关税税率表、汇率列表计算
     * </p>
     */
    private void calculateMaterialShipmentAllPrices(MaterialShipment shipment, ProfitRate profitRate, TariffRateList taxRateList, ExchangeRateList exchangeRateList) {
        AssertionUtils.mustNotNull(shipment, "物料出运不能为空");

        // 1. 计算成本单价（原币）
        // 规则：开票单价优先，合同单价兜底
        var receiptItem = shipment.getMaterialBatch();
        var invoiceUnitPrice = receiptItem != null ? receiptItem.getInvoiceUnitPrice() : null;
        var baseUnitPrice = (invoiceUnitPrice != null && NumberUtil.isGreater(invoiceUnitPrice, BigDecimal.ZERO))
            ? invoiceUnitPrice
            : shipment.getContractUnitPrice();
        AssertionUtils.must(NumberUtil.isGreater(baseUnitPrice, BigDecimal.ZERO), "基础单价不能为空，请确认物料的开票单价或合同单价已配置");

        var purchaseOrder = shipment.getPurchaseOrder();
        AssertionUtils.mustNotNull(purchaseOrder, "物料出运必须关联采购合同，请检查收料批次的采购合同明细");

        // 公式：成本单价（原币） = 基础单价 ÷ (1 + 合同税率/100)（去税）
        var taxRate = NumberUtil.nullToZero(purchaseOrder.getTaxRate());
        var costUnitPrice = taxRate.compareTo(BigDecimal.ZERO) > 0
            ? baseUnitPrice.divide(BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)
            : baseUnitPrice;
        shipment.setCostUnitPrice(costUnitPrice);

        // 2. 从 exchangeRateList 获取汇率
        var currency = purchaseOrder.getCurrency();
        var exchangeRate = exchangeRateList.require(currency);
        shipment.setExchangeRate(exchangeRate);

        if (!NumberUtil.isGreater(exchangeRate, BigDecimal.ZERO)) {
            shipment.setClearanceUnitPrice(null);
            shipment.setCustomsUnitPrice(null);
            return;
        }

        // 公式：清关单价（美元） = 成本单价（原币） ÷ 汇率
        var clearanceUnitPrice = costUnitPrice.divide(exchangeRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        shipment.setClearanceUnitPrice(clearanceUnitPrice);

        // 3. 使用利润率计算报关单价
        if (profitRate == null || profitRate.getCostRate() == null || NumberUtil.isLessOrEqual(profitRate.getCostRate(), BigDecimal.ZERO)) {
            shipment.setCustomsUnitPrice(null);
            shipment.setCostRate(null);
            shipment.setProfitRateId(null);
        } else {
            var costRate = profitRate.getCostRate();
            // 公式：报关单价 = 成本单价 ÷ 汇率 ÷ 成本率
            shipment.setCustomsUnitPrice(costUnitPrice.divide(exchangeRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP).divide(costRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
            shipment.setProfitRateId(profitRate.getId());
            shipment.setCostRate(costRate);
        }

        // 4. 使用关税税率表计算关税（物料出运只设置税率，不计算税金）
        if (taxRateList != null) {
            shipment.setTariffRate(taxRateList.getTotalRate());
        }
    }

    /**
     * 计算成衣单件平均成本（有成本单时）
     * <p>
     * 场景：查询出货单列表时，计算单件平均成本用于展示
     * <br>
     * 公式：成本价 = Σ(materialCosts.consumeAmountUsd) / shipQuantity
     * </p>
     */
    private BigDecimal calculateBulkShipmentCostUnitPrice(BulkShipment shipment) {
        if (shipment == null || shipment.getBulkCost() == null) return null;
        if (shipment.getShipQuantity() == null || shipment.getShipQuantity() <= 0) return null;

        var materialCosts = shipment.getBulkCost().getMaterialCosts();
        if (materialCosts == null || materialCosts.isEmpty()) return null;

        var totalCostUsd = materialCosts.stream()
            .filter(mc -> AssertionUtils.hasTheSameId(mc.getBulkShipment(), shipment))
            .map(mc -> AmountUtil.roundMoney(NumberUtil.nullToZero(mc.getConsumeAmountUsd())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (NumberUtil.isLessOrEqual(totalCostUsd, BigDecimal.ZERO)) return null;

        return totalCostUsd.divide(BigDecimal.valueOf(shipment.getShipQuantity()), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 计算成衣预估成本单价（无成本单时）
     * <p>
     * 场景：成本单未生成时，预估成衣成本
     * <br>
     * 公式：成本单价（美元） = 物料成本（美元） + 加工费（美元）
     * </p>
     *
     * <h3>物料成本计算公式</h3>
     * <ul>
     *   <li>公式：物料成本（美元/件）= Σ(单价去税 × 单耗 ÷ 转换率 ÷ 汇率)</li>
     *   <li>规则：只计算合同生效的采购计划</li>
     * </ul>
     *
     * <h3>加工费计算公式</h3>
     * <ul>
     *   <li>步骤1：加工单价（含税） = ProductionSchedule.unitPrice</li>
     *   <li>步骤2：去税 = 加工单价 ÷ (1 + ProductionSchedule.contract.taxRate)</li>
     *   <li>步骤3：转美元 = 加工单价（去税） ÷ 汇率</li>
     * </ul>
     */
    private BigDecimal calculateBulkShipmentEstimatedCostUnitPrice(BulkShipment shipment,
                                                                   ProductionSchedule productionSchedule,
                                                                   ExchangeRateList exchangeRateList) {

        if (shipment == null || shipment.getShipQuantity() == null || shipment.getShipQuantity() <= 0)
            return null;

        // 1. 计算物料成本（去税 + 汇率转换）
        var materialCost = calculateMaterialCost(shipment, exchangeRateList);

        // 2. 计算加工费（去税 + 汇率转换）
        var processingCostUsd = calculateProcessingCostUsd(productionSchedule, exchangeRateList);

        // 公式：成本单价（美元） = 物料成本 + 加工费（美元）
        if (materialCost == null && processingCostUsd == null) return null;
        if (materialCost == null) return processingCostUsd;
        if (processingCostUsd == null) return materialCost;
        return NumberUtil.add(materialCost, processingCostUsd);
    }

    /**
     * 计算加工费（美元）
     * <p>
     * 公式：
     * <ul>
     *   <li>步骤1：获取加工单价（含税） = ProductionSchedule.unitPrice</li>
     *   <li>步骤2：去税 = 加工单价 ÷ (1 + ProductionSchedule.contract.taxRate)</li>
     *   <li>步骤3：转美元 = 加工单价（去税） ÷ 汇率</li>
     * </ul>
     * </p>
     */
    private BigDecimal calculateProcessingCostUsd(ProductionSchedule productionSchedule,
                                                  ExchangeRateList exchangeRateList) {

        // 1. 获取加工单价
        var scheduleUnitPrice = productionSchedule.getUnitPrice();
        if (scheduleUnitPrice == null || !NumberUtil.isGreater(scheduleUnitPrice, BigDecimal.ZERO)) {
            return null;
        }

        // 2. 获取币种
        var currency = productionSchedule.getCurrency();
        if (currency == null) {
            return null;
        }

        // 3. 获取汇率
        var exchangeRate = exchangeRateList.require(currency);

        // 4. 获取税率
        var contract = productionSchedule.getContract();
        var taxRate = (contract != null && contract.getTaxRate() != null)
            ? contract.getTaxRate()
            : BigDecimal.ZERO;

        // 5. 去税
        BigDecimal processingCostBeforeTax;
        if (NumberUtil.isGreater(taxRate, BigDecimal.ZERO)) {
            // 公式：去税单价 = 含税单价 ÷ (1 + 税率/100)
            var divisor = BigDecimal.ONE.add(
                taxRate.divide(BigDecimal.valueOf(100), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)
            );
            processingCostBeforeTax = scheduleUnitPrice.divide(divisor, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            processingCostBeforeTax = scheduleUnitPrice;
        }

        // 6. 转美元
        // 公式：加工费(美元) = 加工费(原币) ÷ 汇率
        return processingCostBeforeTax.divide(exchangeRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 计算物料成本（美元/件）
     * <p>
     * 公式：物料成本（美元/件）= Σ(单价去税 × 单耗 ÷ 转换率 ÷ 汇率)
     * <br>
     * 规则：只计算合同生效的采购计划
     * <br>
     * 规则：合同未生效返回 0
     * </p>
     */
    private BigDecimal calculateMaterialCost(BulkShipment shipment, ExchangeRateList exchangeRateList) {
        var bulkOrder = shipment.getBulkOrder();
        if (bulkOrder == null) return BigDecimal.ZERO;

        // 1. 获取合同生效的采购计划
        var purchaseSchedules = purchaseScheduleRepository.findByBulkOrder_IdAndStatus(
            bulkOrder.getId(), PurchaseScheduleStatus.CONTRACT_EFFECTIVE);

        // 规则：合同未生效返回 0
        if (purchaseSchedules == null || purchaseSchedules.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalMaterialCostUsd = BigDecimal.ZERO;

        // 2. 遍历计算每种物料成本
        for (var schedule : purchaseSchedules) {
            var materialCostUsd = calculateSingleMaterialCost(schedule, exchangeRateList);
            if (materialCostUsd != null && NumberUtil.isGreater(materialCostUsd, BigDecimal.ZERO)) {
                totalMaterialCostUsd = totalMaterialCostUsd.add(materialCostUsd);
            }
        }

        return NumberUtil.isGreater(totalMaterialCostUsd, BigDecimal.ZERO)
            ? totalMaterialCostUsd
            : BigDecimal.ZERO;
    }

    /**
     * 计算单个物料成本（美元/件）
     * <p>
     * 公式：物料成本（美元）= 单价去税 × 单耗 ÷ 转换率 ÷ 汇率
     * <br>
     * 规则：税率为空或零时不去税
     * <br>
     * 规则：汇率找不到时返回 null
     * </p>
     */
    private BigDecimal calculateSingleMaterialCost(PurchaseSchedule schedule, ExchangeRateList exchangeRateList) {
        // 1. 获取单价（含税）
        var unitPrice = schedule.getUnitPrice();
        if (!NumberUtil.isGreater(unitPrice, BigDecimal.ZERO)) return null;

        // 2. 获取税率并去税
        var purchaseOrder = schedule.getPurchaseOrder();
        var taxRate = (purchaseOrder != null)
            ? NumberUtil.nullToZero(purchaseOrder.getTaxRate())
            : BigDecimal.ZERO;

        BigDecimal unitPriceBeforeTax;
        if (NumberUtil.isGreater(taxRate, BigDecimal.ZERO)) {
            // 公式：去税单价 = 含税单价 ÷ (1 + 税率/100)
            var divisor = BigDecimal.ONE.add(
                taxRate.divide(BigDecimal.valueOf(100), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)
            );
            unitPriceBeforeTax = unitPrice.divide(divisor, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            unitPriceBeforeTax = unitPrice;
        }

        // 3. 获取单耗
        var bulkMaterial = schedule.getBulkMaterial();
        var consumption = (bulkMaterial != null)
            ? bulkMaterial.getProductionConsumption()
            : null;
        if (!NumberUtil.isGreater(consumption, BigDecimal.ZERO)) return null;

        // 4. 获取转换率
        var material = schedule.getMaterial();
        var conversionRate = (material != null && NumberUtil.isGreater(material.getConversionRate(), BigDecimal.ZERO))
            ? material.getConversionRate()
            : BigDecimal.ONE;

        // 5. 获取汇率
        var currency = schedule.getCurrency();
        var exchangeRate = exchangeRateList.get(currency).orElse(null);
        if (exchangeRate == null || !NumberUtil.isGreater(exchangeRate, BigDecimal.ZERO)) return null;

        // 6. 计算物料成本（美元）
        // 公式：物料成本(美元) = 单价去税 × 单耗 ÷ 转换率 ÷ 汇率
        return unitPriceBeforeTax
            .multiply(consumption)
            .divide(conversionRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)
            .divide(exchangeRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }
}
