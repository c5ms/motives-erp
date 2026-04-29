package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.customer.ProfitRate;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 成本单价计算器
 * <p>
 * 负责：成本单价、报关单价、清关单价的计算
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>公式：物料成本单价 = (开票单价 > 0 ? 开票单价 : 合同单价) + 分摊费用单价</li>
 *   <li>公式：分摊费用单价 = 分摊费用总额 / 出运数量</li>
 *   <li>公式：报关单价 = 成本单价 / 成本率</li>
 *   <li>公式：清关单价 = 成本单价</li>
 *   <li>公式：单件成衣成本 = Σ(物料单价 × 大货单耗) + 加工费单价 + 分摊费用单价</li>
 *   <li>规则：开票单价优先，合同单价兜底</li>
 *   <li>规则：分摊费用为空或出运数量为0时不计入成本单价</li>
 * </ul>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>出运委托添加物料 → DeliveryRequestService.addMaterials()</li>
 *   <li>出运委托添加走货计划 → DeliveryRequestService.addBulks()</li>
 *   <li>出运订舱提交 → DeliveryBookingService.submit()</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class PriceCalculator {

    private final MaterialPurchaseReceiptItemRepository receiptItemRepository;
    private final BulkMaterialRepository bulkMaterialRepository;

    /**
     * 获取基础单价
     * <p>
     * 规则：开票单价优先，合同单价兜底
     * </p>
     */
    public BigDecimal getBaseUnitPrice(MaterialPurchaseShipment shipment) {
        var receiptItem = shipment.getReceiptItem();
        var invoiceUnitPrice = receiptItem != null ? receiptItem.getInvoiceUnitPrice() : null;

        // 规则：开票单价 > 0 时优先使用
        if (invoiceUnitPrice != null && NumberUtil.isGreater(invoiceUnitPrice, BigDecimal.ZERO)) {
            return invoiceUnitPrice;
        }

        // 规则：开票单价无效时使用合同单价
        return shipment.getContractUnitPrice();
    }

    /**
     * 计算分摊费用单价（物料出运）
     * <p>
     * 公式：分摊费用单价 = 分摊费用总额 / 出运数量
     * <br>
     * 规则：分摊费用为空或出运数量为0时返回 null
     * </p>
     */
    public BigDecimal getAllocatedShippingCostUnitPrice(MaterialPurchaseShipment shipment) {
        var allocatedCost = shipment.getAllocatedShippingCostUsd();
        var shipQty = shipment.getShipQuantity();

        if (allocatedCost == null || NumberUtil.isLessOrEqual(allocatedCost, BigDecimal.ZERO)) {
            return null;
        }
        if (shipQty == null || NumberUtil.isLessOrEqual(shipQty, BigDecimal.ZERO)) {
            return null;
        }

        return allocatedCost.divide(shipQty, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 计算分摊费用单价（成衣出运）
     * <p>
     * 公式：分摊费用单价 = 分摊费用总额 / 出运数量
     * <br>
     * 规则：分摊费用为空或出运数量为0时返回 null
     * </p>
     */
    public BigDecimal getAllocatedShippingCostUnitPrice(BulkShipment shipment) {
        var allocatedCost = shipment.getShippingCostUsd();
        var shipQty = shipment.getShipQuantity();

        if (allocatedCost == null || NumberUtil.isLessOrEqual(allocatedCost, BigDecimal.ZERO)) {
            return null;
        }
        if (shipQty == null || shipQty <= 0) {
            return null;
        }

        return allocatedCost.divide(BigDecimal.valueOf(shipQty), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 计算出口金额（用于预览/检查）
     * <p>
     * 公式：出口金额 = 基础单价 / 成本率 × 出运数量
     * </p>
     */
    public BigDecimal calculateAdjustedAmount(MaterialPurchaseShipment shipment, BigDecimal costRate) {
        AssertionUtils.must(costRate != null && NumberUtil.isGreater(costRate, BigDecimal.ZERO), "成本率必须大于0");

        var baseUnitPrice = getBaseUnitPrice(shipment);
        if (baseUnitPrice == null || NumberUtil.isLessOrEqual(baseUnitPrice, BigDecimal.ZERO)) {
            return null;
        }

        if (shipment.getShipQuantity() == null || NumberUtil.isLessOrEqual(shipment.getShipQuantity(), BigDecimal.ZERO)) {
            return null;
        }

        // 公式：出口金额 = 基础单价 / 成本率 × 出运数量
        var adjustedUnitPrice = baseUnitPrice.divide(costRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        return adjustedUnitPrice.multiply(shipment.getShipQuantity())
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 计算成衣单件平均成本
     * <p>
     * 场景：查询出货单列表时，计算单件平均成本用于展示
     * <br>
     * 公式：成本价 = Σ(materialCosts.consumeAmountUsd) / shipQuantity
     * </p>
     */
    public BigDecimal calculateBulkShipmentCostUnitPrice(BulkShipment shipment) {
        if (shipment == null || shipment.getShipmentCost() == null) {
            return null;
        }
        if (shipment.getShipQuantity() == null || shipment.getShipQuantity() <= 0) {
            return null;
        }
        var materialCosts = shipment.getShipmentCost().getMaterialCosts();
        if (materialCosts == null || materialCosts.isEmpty()) {
            return null;
        }
        var totalCostUsd = materialCosts.stream()
            .filter(mc -> mc.getBulkShipment() != null && mc.getBulkShipment().getId().equals(shipment.getId()))
            .map(mc -> mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (NumberUtil.isLessOrEqual(totalCostUsd, BigDecimal.ZERO)) {
            return null;
        }
        return totalCostUsd.divide(BigDecimal.valueOf(shipment.getShipQuantity()), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 计算成衣预估成本单价（无成本单时）
     * <p>
     * 场景：成本单未生成时，用物料单价 × 大货单耗 + 加工费单价预估成衣成本
     * <br>
     * 公式：单件成衣成本 = Σ(物料单价 × 大货单耗) + 加工费单价
     * <br>
     * 规则：物料单价 = 开票单价 > 0 ? 开票单价 : 合同单价（与物料出口逻辑一致）
     * <br>
     * 规则：加工费单价 = 发票单价 > 0 ? 发票单价 : 排产单价（结算发票单价优先，排产单价兜底）
     * </p>
     */
    public BigDecimal calculateBulkShipmentEstimatedCostUnitPrice(BulkShipment shipment) {
        if (shipment == null || shipment.getShipQuantity() == null || shipment.getShipQuantity() <= 0) {
            return null;
        }

        var productionSchedule = shipment.getProductionSchedule();
        if (productionSchedule == null) {
            return null;
        }

        // 计算物料成本
        var materialCost = calculateMaterialCost(shipment, productionSchedule);

        // 计算加工费成本
        var processingCost = calculateProcessingCost(shipment, productionSchedule);

        // 公式：成衣成本价 = 物料成本价 + 加工费成本价
        if (materialCost == null && processingCost == null) {
            return null;
        }

        var totalCost = BigDecimal.ZERO;
        if (materialCost != null) {
            totalCost = totalCost.add(materialCost);
        }
        if (processingCost != null) {
            totalCost = totalCost.add(processingCost);
        }

        return totalCost;
    }

    /**
     * 计算物料成本
     * <p>
     * 公式：物料成本 = Σ(物料单价 × 大货单耗)
     * </p>
     */
    private BigDecimal calculateMaterialCost(BulkShipment shipment, ProductionSchedule productionSchedule) {
        var bulkOrder = shipment.getBulkOrder();
        if (bulkOrder == null || bulkOrder.getBom() == null) {
            return null;
        }

        var bomId = bulkOrder.getBom().getId();
        var bulkMaterials = bulkMaterialRepository.findByBomIdAndConfirmed(bomId);
        if (bulkMaterials == null || bulkMaterials.isEmpty()) {
            return null;
        }

        var scheduleId = productionSchedule.getId();
        var receiptItems = receiptItemRepository.findByProductionScheduleId(scheduleId);
        if (receiptItems == null || receiptItems.isEmpty()) {
            return null;
        }

        // 构建物料ID -> 单价映射（开票单价优先，合同单价兜底）
        Map<Long, BigDecimal> materialPriceMap = receiptItems.stream()
            .filter(item -> item.getMaterial() != null)
            .collect(Collectors.groupingBy(
                item -> item.getMaterial().getId(),
                Collectors.reducing(
                    BigDecimal.ZERO,
                    item -> {
                        var invoiceUnitPrice = item.getInvoiceUnitPrice();
                        var contractUnitPrice = item.getContractUnitPrice();
                        // 规则：开票单价优先，合同单价兜底
                        return (invoiceUnitPrice != null && NumberUtil.isGreater(invoiceUnitPrice, BigDecimal.ZERO))
                            ? invoiceUnitPrice
                            : (contractUnitPrice != null ? contractUnitPrice : BigDecimal.ZERO);
                    },
                    (a, b) -> NumberUtil.isGreater(a, b) ? a : b
                )
            ));

        BigDecimal totalMaterialCost = BigDecimal.ZERO;
        for (var bulkMaterial : bulkMaterials) {
            var material = bulkMaterial.getMaterial();
            if (material == null) {
                continue;
            }

            var consumption = bulkMaterial.getProductionConsumption();
            if (consumption == null || NumberUtil.isLessOrEqual(consumption, BigDecimal.ZERO)) {
                continue;
            }

            var materialId = material.getId();
            var unitPrice = materialPriceMap.get(materialId);

            if (unitPrice == null || NumberUtil.isLessOrEqual(unitPrice, BigDecimal.ZERO)) {
                continue;
            }

            // 公式：物料成本 = 物料单价 × 大货单耗
            var materialCost = unitPrice.multiply(consumption)
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            totalMaterialCost = totalMaterialCost.add(materialCost);
        }

        if (NumberUtil.isLessOrEqual(totalMaterialCost, BigDecimal.ZERO)) {
            return null;
        }

        return totalMaterialCost;
    }

    /**
     * 计算加工费成本
     * <p>
     * 公式：加工费单价 = 发票单价 > 0 ? 发票单价 : 排产单价
     * <br>
     * 规则：结算发票单价优先，排产单价兜底
     * </p>
     */
    private BigDecimal calculateProcessingCost(BulkShipment shipment, ProductionSchedule productionSchedule) {
        var invoiceUnitPrice = shipment.getInvoiceUnitPrice();

        // 规则：结算发票单价优先
        if (invoiceUnitPrice != null && NumberUtil.isGreater(invoiceUnitPrice, BigDecimal.ZERO)) {
            return invoiceUnitPrice;
        }

        // 规则：排产单价兜底
        var scheduleUnitPrice = productionSchedule.getUnitPrice();
        if (scheduleUnitPrice != null && NumberUtil.isGreater(scheduleUnitPrice, BigDecimal.ZERO)) {
            return scheduleUnitPrice;
        }

        return null;
    }

    /**
     * 计算成衣出货单的三个单价字段（成本单价、报关单价、清关单价）
     * <p>
     * 场景：出运委托添加大货走货计划时、出运订舱提交时
     * <br>
     * 公式：基础成本单价 = 成本单存在 ? calculateBulkShipmentCostUnitPrice : calculateBulkShipmentEstimatedCostUnitPrice
     * <br>
     * 公式：分摊费用单价 = 分摊费用总额 / 出运数量（分摊费用为空时为 0）
     * <br>
     * 公式：成本单价 = 基础成本单价 + 分摊费用单价
     * <br>
     * 公式：报关单价 = 成本单价 / 成本率（成本率缺失时为 null）
     * <br>
     * 公式：清关单价 = 成本单价
     * </p>
     *
     * @return 成本率缺失时返回 false，否则返回 true
     */
    public boolean calculateBulkShipmentPrices(BulkShipment shipment, ProfitRate profitRate) {
        AssertionUtils.must(shipment != null, "出货单不能为空");

        // 公式：基础成本单价 = 成本单存在 ? calculateBulkShipmentCostUnitPrice : calculateBulkShipmentEstimatedCostUnitPrice
        var baseCostUnitPrice = calculateBulkShipmentCostUnitPrice(shipment);
        if (baseCostUnitPrice == null) {
            baseCostUnitPrice = calculateBulkShipmentEstimatedCostUnitPrice(shipment);
        }

        // 公式：分摊费用单价 = 分摊费用总额 / 出运数量
        var allocatedCostUnitPrice = getAllocatedShippingCostUnitPrice(shipment);

        // 公式：成本单价 = 基础成本单价 + 分摊费用单价
        var costUnitPrice = baseCostUnitPrice;
        if (allocatedCostUnitPrice != null && NumberUtil.isGreater(allocatedCostUnitPrice, BigDecimal.ZERO)) {
            if (costUnitPrice != null) {
                costUnitPrice = costUnitPrice.add(allocatedCostUnitPrice)
                    .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            } else {
                costUnitPrice = allocatedCostUnitPrice;
            }
        }
        shipment.setCostUnitPrice(costUnitPrice);

        // 公式：清关单价 = 成本单价
        shipment.setClearanceUnitPrice(costUnitPrice);

        // 计算报关单价
        if (profitRate == null || profitRate.getCostRate() == null || NumberUtil.isLessOrEqual(profitRate.getCostRate(), BigDecimal.ZERO)) {
            shipment.setCustomsUnitPrice(null);
            shipment.setCostRate(null);
            shipment.setProfitRateId(null);
            return false;
        }

        var costRate = profitRate.getCostRate();
        shipment.setCostRate(costRate);
        shipment.setProfitRateId(profitRate.getId());

        if (costUnitPrice != null && NumberUtil.isGreater(costUnitPrice, BigDecimal.ZERO)) {
            // 公式：报关单价 = 成本单价 / 成本率
            var customsUnitPrice = costUnitPrice.divide(costRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            shipment.setCustomsUnitPrice(customsUnitPrice);
        }

        return true;
    }

    /**
     * 计算物料出运的三个单价字段（成本单价、报关单价、清关单价）
     * <p>
     * 场景：出运委托添加物料时、出运订舱添加出运委托时
     * <br>
     * 公式：成本单价 = (开票单价 > 0 ? 开票单价 : 合同单价) + 分摊费用单价
     * <br>
     * 公式：分摊费用单价 = 分摊费用总额 / 出运数量（分摊费用为空时为 0）
     * <br>
     * 规则：成本单价为空时强制校验报错
     * <br>
     * 公式：报关单价 = 成本单价 / 成本率（成本率缺失时为 null）
     * <br>
     * 公式：清关单价 = 成本单价
     * </p>
     *
     * @return 成本率缺失时返回 false，否则返回 true
     */
    public boolean calculateMaterialPurchaseShipmentPrices(MaterialPurchaseShipment shipment, ProfitRate profitRate) {
        AssertionUtils.must(shipment != null, "物料出运不能为空");

        // 公式：基础单价 = 开票单价 > 0 ? 开票单价 : 合同单价
        var baseUnitPrice = getBaseUnitPrice(shipment);
        AssertionUtils.must(baseUnitPrice != null && NumberUtil.isGreater(baseUnitPrice, BigDecimal.ZERO), "成本单价不能为空，请确认物料的开票单价或合同单价已配置");

        // 公式：分摊费用单价 = 分摊费用总额 / 出运数量
        var allocatedCostUnitPrice = getAllocatedShippingCostUnitPrice(shipment);

        // 公式：成本单价 = 基础单价 + 分摊费用单价
        var costUnitPrice = baseUnitPrice;
        if (allocatedCostUnitPrice != null && NumberUtil.isGreater(allocatedCostUnitPrice, BigDecimal.ZERO)) {
            costUnitPrice = costUnitPrice.add(allocatedCostUnitPrice)
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        }
        shipment.setCostUnitPrice(costUnitPrice);

        // 公式：清关单价 = 成本单价
        shipment.setClearanceUnitPrice(costUnitPrice);

        // 计算报关单价
        if (profitRate == null || profitRate.getCostRate() == null || NumberUtil.isLessOrEqual(profitRate.getCostRate(), BigDecimal.ZERO)) {
            shipment.setCustomsUnitPrice(null);
            return false;
        }

        var costRate = profitRate.getCostRate();

        // 公式：报关单价 = 成本单价 / 成本率
        var customsUnitPrice = costUnitPrice.divide(costRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        shipment.setCustomsUnitPrice(customsUnitPrice);
        shipment.setProfitRateId(profitRate.getId());
        shipment.setCostRate(costRate);

        if (shipment.getShipQuantity() != null && NumberUtil.isGreater(shipment.getShipQuantity(), BigDecimal.ZERO)) {
            // 公式：报关金额 = 报关单价 × 出运数量
            var customsAmount = customsUnitPrice.multiply(shipment.getShipQuantity())
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            shipment.setAdjustedAmount(customsAmount);
        }

        return true;
    }

    /**
     * 计算物料出运的成本单价（使用已存储的 costRate）
     * <p>
     * 场景：费用分摊确认时
     * <br>
     * 公式：成本单价 = 基础单价 + 分摊费用单价
     * <br>
     * 公式：报关单价 = 成本单价 / 已存储的成本率
     * <br>
     * 规则：使用 shipment.getCostRate() 而非最新 ProfitRate
     * </p>
     */
    public void calculateMaterialPurchaseShipmentPricesWithStoredCostRate(MaterialPurchaseShipment shipment) {
        AssertionUtils.must(shipment != null, "物料出运不能为空");

        // 公式：基础单价 = 开票单价 > 0 ? 开票单价 : 合同单价
        var baseUnitPrice = getBaseUnitPrice(shipment);
        AssertionUtils.must(baseUnitPrice != null && NumberUtil.isGreater(baseUnitPrice, BigDecimal.ZERO), "成本单价不能为空，请确认物料的开票单价或合同单价已配置");

        // 公式：分摊费用单价 = 分摊费用总额 / 出运数量
        var allocatedCostUnitPrice = getAllocatedShippingCostUnitPrice(shipment);

        // 公式：成本单价 = 基础单价 + 分摊费用单价
        var costUnitPrice = baseUnitPrice;
        if (allocatedCostUnitPrice != null && NumberUtil.isGreater(allocatedCostUnitPrice, BigDecimal.ZERO)) {
            costUnitPrice = costUnitPrice.add(allocatedCostUnitPrice)
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        }
        shipment.setCostUnitPrice(costUnitPrice);

        // 公式：清关单价 = 成本单价
        shipment.setClearanceUnitPrice(costUnitPrice);

        // 规则：使用已存储的 costRate 计算报关单价
        var storedCostRate = shipment.getCostRate();
        if (storedCostRate == null || NumberUtil.isLessOrEqual(storedCostRate, BigDecimal.ZERO)) {
            shipment.setCustomsUnitPrice(null);
            return;
        }

        // 公式：报关单价 = 成本单价 / 成本率
        var customsUnitPrice = costUnitPrice.divide(storedCostRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        shipment.setCustomsUnitPrice(customsUnitPrice);

        if (shipment.getShipQuantity() != null && NumberUtil.isGreater(shipment.getShipQuantity(), BigDecimal.ZERO)) {
            // 公式：报关金额 = 报关单价 × 出运数量
            var customsAmount = customsUnitPrice.multiply(shipment.getShipQuantity())
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            shipment.setAdjustedAmount(customsAmount);
        }
    }

    /**
     * 计算成衣出货单的成本单价（使用已存储的 costRate）
     * <p>
     * 场景：费用分摊确认时
     * <br>
     * 公式：成本单价 = 基础成本单价 + 分摊费用单价
     * <br>
     * 公式：报关单价 = 成本单价 / 已存储的成本率
     * <br>
     * 规则：使用 shipment.getCostRate() 而非最新 ProfitRate
     * </p>
     */
    public void calculateBulkShipmentPricesWithStoredCostRate(BulkShipment shipment) {
        AssertionUtils.must(shipment != null, "出货单不能为空");

        // 公式：基础成本单价 = 成本单存在 ? calculateBulkShipmentCostUnitPrice : calculateBulkShipmentEstimatedCostUnitPrice
        var baseCostUnitPrice = calculateBulkShipmentCostUnitPrice(shipment);
        if (baseCostUnitPrice == null) {
            baseCostUnitPrice = calculateBulkShipmentEstimatedCostUnitPrice(shipment);
        }

        // 公式：分摊费用单价 = 分摊费用总额 / 出运数量
        var allocatedCostUnitPrice = getAllocatedShippingCostUnitPrice(shipment);

        // 公式：成本单价 = 基础成本单价 + 分摊费用单价
        var costUnitPrice = baseCostUnitPrice;
        if (allocatedCostUnitPrice != null && NumberUtil.isGreater(allocatedCostUnitPrice, BigDecimal.ZERO)) {
            if (costUnitPrice != null) {
                costUnitPrice = costUnitPrice.add(allocatedCostUnitPrice)
                    .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            } else {
                costUnitPrice = allocatedCostUnitPrice;
            }
        }
        shipment.setCostUnitPrice(costUnitPrice);

        // 公式：清关单价 = 成本单价
        shipment.setClearanceUnitPrice(costUnitPrice);

        // 规则：使用已存储的 costRate 计算报关单价
        var storedCostRate = shipment.getCostRate();
        if (storedCostRate == null || NumberUtil.isLessOrEqual(storedCostRate, BigDecimal.ZERO)) {
            shipment.setCustomsUnitPrice(null);
            return;
        }

        if (costUnitPrice != null && NumberUtil.isGreater(costUnitPrice, BigDecimal.ZERO)) {
            // 公式：报关单价 = 成本单价 / 成本率
            var customsUnitPrice = costUnitPrice.divide(storedCostRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            shipment.setCustomsUnitPrice(customsUnitPrice);
        }
    }
}
