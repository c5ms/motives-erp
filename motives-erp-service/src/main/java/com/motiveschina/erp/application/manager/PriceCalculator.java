package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.customer.ProfitRate;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 出口单价计算器
 * <p>
 * 负责：物料出口单价和出口金额的计算
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>公式：基础单价 = 开票单价 > 0 ? 开票单价 : 合同单价</li>
 *   <li>公式：出口单价 = 基础单价 / 成本率</li>
 *   <li>公式：出口金额 = 出口单价 × 出运数量</li>
 *   <li>规则：开票单价优先，合同单价兜底</li>
 * </ul>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>出运委托添加物料 → DeliveryRequestService.addMaterial()</li>
 *   <li>出运订舱更新成本率 → DeliveryBookingService.updateMarkupCoefficient()</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class PriceCalculator {

    /**
     * 计算物料出口单价和出口金额
     * <p>
     * 场景：物料出运时，根据利润率配置计算出口单价
     * <br>
     * 流程：获取基础单价 → 计算出口单价 → 计算出口金额
     * </p>
     */
    public void calculateMaterialExportPrice(MaterialPurchaseShipment shipment, ProfitRate profitRate) {
        AssertionUtils.must(shipment != null, "物料出运不能为空");
        AssertionUtils.must(profitRate != null && profitRate.getCostRate() != null, "成本率不能为空");
        AssertionUtils.must(NumberUtil.isGreater(profitRate.getCostRate(), BigDecimal.ZERO), "成本率必须大于0");

        var baseUnitPrice = getBaseUnitPrice(shipment);
        if (baseUnitPrice == null || NumberUtil.isLessOrEqual(baseUnitPrice, BigDecimal.ZERO)) {
            return;
        }

        // 公式：出口单价 = 基础单价 / 成本率
        var adjustedUnitPrice = baseUnitPrice.divide(profitRate.getCostRate(), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        shipment.setAdjustedUnitPrice(adjustedUnitPrice);
        shipment.setProfitRateId(profitRate.getId());

        if (shipment.getShipQuantity() != null && NumberUtil.isGreater(shipment.getShipQuantity(), BigDecimal.ZERO)) {
            // 公式：出口金额 = 出口单价 × 出运数量
            var adjustedAmount = adjustedUnitPrice.multiply(shipment.getShipQuantity())
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            shipment.setAdjustedAmount(adjustedAmount);
        }
    }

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
     * 计算物料出口单价（返回计算结果，不修改实体）
     * <p>
     * 场景：需要预览出口单价时使用
     * </p>
     */
    public BigDecimal calculateAdjustedUnitPrice(MaterialPurchaseShipment shipment, BigDecimal costRate) {
        AssertionUtils.must(costRate != null && NumberUtil.isGreater(costRate, BigDecimal.ZERO), "成本率必须大于0");

        var baseUnitPrice = getBaseUnitPrice(shipment);
        if (baseUnitPrice == null || NumberUtil.isLessOrEqual(baseUnitPrice, BigDecimal.ZERO)) {
            return null;
        }

        // 公式：出口单价 = 基础单价 / 成本率
        return baseUnitPrice.divide(costRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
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
}
