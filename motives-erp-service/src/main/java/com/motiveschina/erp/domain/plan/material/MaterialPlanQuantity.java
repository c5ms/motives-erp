package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Embeddable
@Getter
@Setter(AccessLevel.PRIVATE)
@EqualsAndHashCode
public class MaterialPlanQuantity {

    @Column(name = "demand_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.ZERO;

    @Column(name = "purchase_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseQty = BigDecimal.ZERO;

    @Column(name = "transfer_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal transferQty = BigDecimal.ZERO;

    @Column(name = "pending_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal pendingQty = BigDecimal.ZERO;

    public static MaterialPlanQuantity empty() {
        return new MaterialPlanQuantity();
    }

    public static MaterialPlanQuantity of(BigDecimal demandQty, BigDecimal purchaseQty, BigDecimal transferQty, BigDecimal pendingQty) {
        var quantity = new MaterialPlanQuantity();
        quantity.setDemandQty(demandQty != null ? demandQty : BigDecimal.ZERO);
        quantity.setPurchaseQty(purchaseQty != null ? purchaseQty : BigDecimal.ZERO);
        quantity.setTransferQty(transferQty != null ? transferQty : BigDecimal.ZERO);
        quantity.setPendingQty(pendingQty != null ? pendingQty : BigDecimal.ZERO);
        return quantity;
    }

    /**
     * 使用新的采购总量重新计算待获取量，返回新的值对象
     *
     * @param newPurchaseQty 新的采购总量（不是增量）
     * @return 新的值对象，包含重新计算的待获取量
     */
    public MaterialPlanQuantity withPurchaseQty(BigDecimal newPurchaseQty) {
        if (newPurchaseQty == null || newPurchaseQty.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("采购量不能为负数");
        }
        var newPendingQty = this.demandQty.subtract(newPurchaseQty).subtract(this.transferQty);
        if (newPendingQty.compareTo(BigDecimal.ZERO) < 0) {
            newPendingQty = BigDecimal.ZERO;
        }
        return of(this.demandQty, newPurchaseQty, this.transferQty, newPendingQty);
    }

    public MaterialPlanQuantity withDemandQty(BigDecimal newDemandQty) {
        if (newDemandQty == null || newDemandQty.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("需求量不能为负数");
        }
        var newPendingQty = newDemandQty.subtract(this.purchaseQty).subtract(this.transferQty);
        if (newPendingQty.compareTo(BigDecimal.ZERO) < 0) {
            newPendingQty = BigDecimal.ZERO;
        }
        return of(newDemandQty, this.purchaseQty, this.transferQty, newPendingQty);
    }

    public boolean isEmpty() {
        return this.demandQty.compareTo(BigDecimal.ZERO) <= 0;
    }

    public boolean hasPurchaseAny() {
        return this.purchaseQty.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean hasPurchaseAll() {
        return this.purchaseQty.compareTo(this.demandQty) >= 0;
    }

    public BigDecimal getObtainedQty() {
        return this.purchaseQty.add(this.transferQty);
    }

    public BigDecimal getObtainedPercentage() {
        if (this.demandQty.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        var obtainedQty = getObtainedQty();
        return obtainedQty.divide(this.demandQty, 4, java.math.RoundingMode.HALF_UP)
            .multiply(new BigDecimal(100))
            .setScale(2, java.math.RoundingMode.HALF_UP);
    }

}
