package com.motiveschina.erp.domain.bulk.budget;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import cn.hutool.core.util.NumberUtil;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Table(name = "bulk_budget_item")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkBudgetItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id", nullable = false)
    private BulkBudget budget;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id", nullable = false)
    private BulkOrder bulkOrder;

    @Column(name = "gp", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal gp = BigDecimal.ZERO;

    // 单件利润
    @Column(name = "unit_profit", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitProfit = BigDecimal.ZERO;

    @Column(name = "processing_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingFee = BigDecimal.ZERO;

    @Column(name = "shipping_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal shippingFee = BigDecimal.ZERO;

    @Column(name = "management_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal managementFee = BigDecimal.ZERO;

    @Column(name = "other_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal otherFee = BigDecimal.ZERO;

    @Column(name = "total_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalFee = BigDecimal.ZERO;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @Column(name = "fabric_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal fabricFee = BigDecimal.ZERO;

    @Column(name = "accessory_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal accessoryFee = BigDecimal.ZERO;

    // FOB成本（面料+辅料+加工）
    @Column(name = "fob_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal fobCost = BigDecimal.ZERO;

    // 佣金
    @Column(name = "commission", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal commission = BigDecimal.ZERO;

    // 税金
    @Column(name = "tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal tax = BigDecimal.ZERO;

    public void tidy() {
        // 计算FOB成本（面料+辅料+加工）
        this.fobCost = NumberUtil.add(
            this.fabricFee != null ? this.fabricFee : BigDecimal.ZERO,
            this.accessoryFee != null ? this.accessoryFee : BigDecimal.ZERO,
            this.processingFee != null ? this.processingFee : BigDecimal.ZERO
        );

        // 计算总成本（包含佣金和税金）
        this.totalFee = NumberUtil.add(
            this.fabricFee != null ? this.fabricFee : BigDecimal.ZERO,
            this.accessoryFee != null ? this.accessoryFee : BigDecimal.ZERO,
            this.processingFee != null ? this.processingFee : BigDecimal.ZERO,
            this.shippingFee != null ? this.shippingFee : BigDecimal.ZERO,
            this.managementFee != null ? this.managementFee : BigDecimal.ZERO,
            this.otherFee != null ? this.otherFee : BigDecimal.ZERO,
            this.commission != null ? this.commission : BigDecimal.ZERO,
            this.tax != null ? this.tax : BigDecimal.ZERO
        );

        // 计算单件利润（单价-总成本）
        if (this.unitPrice != null && NumberUtil.isGreater(this.unitPrice, BigDecimal.ZERO)) {
            this.unitProfit = this.unitPrice.subtract(this.totalFee);
            var subtract = this.unitPrice.subtract(this.totalFee);
            this.gp = subtract.divide(this.unitPrice, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
        } else {
            this.unitProfit = BigDecimal.ZERO;
            this.gp = BigDecimal.ZERO;
        }
    }

}
