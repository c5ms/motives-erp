package com.motiveschina.erp.domain.order;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Getter
@Setter
@FieldNameConstants
public class SalesOrderBudget {

    /**
     * 单件加工费
     */
    private BigDecimal processingFee = BigDecimal.ZERO;

    /**
     * 单件物料费
     */
    private BigDecimal materialFee = BigDecimal.ZERO;

    /**
     * 单件运输费
     */
    private BigDecimal shippingFee = BigDecimal.ZERO;

    /**
     * 单件管理费
     */
    private BigDecimal managementFee = BigDecimal.ZERO;

    /**
     * 单件其他费
     */
    private BigDecimal otherFee = BigDecimal.ZERO;

    /**
     * 单件总费用
     */
    private BigDecimal totalFee = BigDecimal.ZERO;

    /**
     * 单件利润
     */
    private BigDecimal gp = BigDecimal.ZERO;

    /**
     * 预算单价
     */
    private BigDecimal unitPrice = BigDecimal.ZERO;

    public static SalesOrderBudget empty() {
        return SalesOrderBudget.builder().build();
    }

    @Builder
    public static SalesOrderBudget of(BigDecimal processingFee,
                                      BigDecimal materialFee,
                                      BigDecimal shippingFee,
                                      BigDecimal managementFee,
                                      BigDecimal otherFee,
                                      BigDecimal unitPrice) {

        var budget = new SalesOrderBudget();
        budget.setProcessingFee(processingFee);
        budget.setMaterialFee(materialFee);
        budget.setShippingFee(shippingFee);
        budget.setManagementFee(managementFee);
        budget.setOtherFee(otherFee);
        budget.setUnitPrice(unitPrice);

        // 计算总成本
        budget.totalFee = BigDecimal.ZERO;
        budget.totalFee = budget.totalFee.add(processingFee == null ? BigDecimal.ZERO : processingFee);
        budget.totalFee = budget.totalFee.add(materialFee == null ? BigDecimal.ZERO : materialFee);
        budget.totalFee = budget.totalFee.add(shippingFee == null ? BigDecimal.ZERO : shippingFee);
        budget.totalFee = budget.totalFee.add(managementFee == null ? BigDecimal.ZERO : managementFee);
        budget.totalFee = budget.totalFee.add(otherFee == null ? BigDecimal.ZERO : otherFee);

        // 计算毛利率
        // todo 创建预算的时候给定的单价不应该允许 null或者小于0？
        if (null != unitPrice && NumberUtil.isGreater(unitPrice, BigDecimal.ZERO)) {
            var subtract = unitPrice.subtract(budget.totalFee);
            budget.gp = subtract.divide(unitPrice, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
        }

        return budget;
    }

    // todo 检查预算的有效性逻辑是否合理
    public boolean isEffective() {
        return !Objects.equals(this.totalFee, BigDecimal.ZERO) &&
               !Objects.equals(this.gp, BigDecimal.ZERO) &&
               !Objects.equals(this.processingFee, BigDecimal.ZERO) &&
               !Objects.equals(this.materialFee, BigDecimal.ZERO) &&
               !Objects.equals(this.shippingFee, BigDecimal.ZERO) &&
               !Objects.equals(this.managementFee, BigDecimal.ZERO) &&
               !Objects.equals(this.otherFee, BigDecimal.ZERO) &&
               !Objects.equals(this.unitPrice, BigDecimal.ZERO);
    }
}
