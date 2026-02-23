package com.motiveschina.erp.domain.bulk.budget;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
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
    @JoinColumn(name = "bulk_budget_id")
    private BulkBudget budget;

    @OneToOne
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    // 毛利率
    @Column(name = "gp", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal gp = BigDecimal.ZERO;

    // 单件利润
    @Column(name = "unit_profit", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitProfit = BigDecimal.ZERO;

    // 加工费
    @Column(name = "processing_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingFee = BigDecimal.ZERO;

    // 运输费
    @Column(name = "shipping_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal shippingFee = BigDecimal.ZERO;

    // 管理费
    @Column(name = "management_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal managementFee = BigDecimal.ZERO;

    // 其他费
    @Column(name = "other_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal otherFee = BigDecimal.ZERO;

    // 总成本
    @Column(name = "total_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalCost = BigDecimal.ZERO;

    // 预算单价
    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    // 面料费
    @Column(name = "fabric_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal fabricFee = BigDecimal.ZERO;

    // 辅料费
    @Column(name = "accessory_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal accessoryFee = BigDecimal.ZERO;

    // FOB成本（面料+辅料+加工费）
    @Column(name = "fob_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal fobCost = BigDecimal.ZERO;

    // 佣金费
    @Column(name = "commission", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal commission = BigDecimal.ZERO;

    // 税费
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
        this.totalCost = NumberUtil.add(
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
            this.unitProfit = this.unitPrice.subtract(this.totalCost);
            var subtract = this.unitPrice.subtract(this.totalCost);
            this.gp = subtract.divide(this.unitPrice, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
        } else {
            this.unitProfit = BigDecimal.ZERO;
            this.gp = BigDecimal.ZERO;
        }
    }

}
