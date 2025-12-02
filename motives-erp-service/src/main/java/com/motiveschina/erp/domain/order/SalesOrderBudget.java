package com.motiveschina.erp.domain.order;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Getter
@Setter
@FieldNameConstants
public class SalesOrderBudget {

    /**
     * 单件加工费
     */
    private BigDecimal processingFee;

    /**
     * 单件物料费
     */
    private BigDecimal materialFee;

    /**
     * 单件运输费
     */
    private BigDecimal shippingFee;

    /**
     * 单件管理费
     */
    private BigDecimal managementFee;

    /**
     * 单件其他费
     */
    private BigDecimal otherFee;

    /**
     * 单件总费用
     */
    private BigDecimal totalFee;

    /**
     * gp
     */
    private BigDecimal gp;


    @Builder
    public static SalesOrderBudget of(BigDecimal processingFee, BigDecimal materialFee, BigDecimal shippingFee, BigDecimal managementFee, BigDecimal otherFee) {
        var budget = new SalesOrderBudget();
        budget.setProcessingFee(processingFee);
        budget.setMaterialFee(materialFee);
        budget.setShippingFee(shippingFee);
        budget.setManagementFee(managementFee);
        budget.setOtherFee(otherFee);
        budget.calculateTotalFee();
        return budget;
    }

    private void calculateTotalFee() {
        BigDecimal totalFee = processingFee == null ? BigDecimal.ZERO : processingFee;
        totalFee = totalFee.add(materialFee == null ? BigDecimal.ZERO : materialFee);
        totalFee = totalFee.add(shippingFee == null ? BigDecimal.ZERO : shippingFee);
        totalFee = totalFee.add(managementFee == null ? BigDecimal.ZERO : managementFee);
        totalFee = totalFee.add(otherFee == null ? BigDecimal.ZERO : otherFee);
        this.totalFee = totalFee;
    }

    public SalesOrderBudget calculateGP(BigDecimal unitPrice) {
        if (unitPrice != null && totalFee != null && unitPrice.compareTo(BigDecimal.ZERO) > 0) {
            var subtract = unitPrice.subtract(totalFee);
            this.gp = subtract.divide(unitPrice, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
        } else {
            this.gp = null;
        }
        return this;
    }

}
