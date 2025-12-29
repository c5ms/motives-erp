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
@Setter(AccessLevel.PROTECTED)
@EqualsAndHashCode
public class MaterialPlanQuantity {

    @Column(name = "demand_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.ZERO;

    @Column(name = "acquired_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal acquiredQty = BigDecimal.ZERO;

    @Column(name = "pending_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal pendingQty = BigDecimal.ZERO;

    public static MaterialPlanQuantity empty() {
        return new MaterialPlanQuantity();
    }

    public static MaterialPlanQuantity ofDemand(BigDecimal demandQty) {
        if (demandQty == null || demandQty.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("需求数量不能为负数");
        }
        return of(demandQty, BigDecimal.ZERO, demandQty);
    }

    public static MaterialPlanQuantity of(BigDecimal demandQty, BigDecimal acquiredQty, BigDecimal pendingQty) {
        var quantity = new MaterialPlanQuantity();
        quantity.setDemandQty(demandQty != null ? demandQty : BigDecimal.ZERO);
        quantity.setAcquiredQty(acquiredQty != null ? acquiredQty : BigDecimal.ZERO);
        quantity.setPendingQty(pendingQty != null ? pendingQty : BigDecimal.ZERO);
        return quantity;
    }

    /**
     * 使用新的已满足总量重新计算待获取量，返回新的值对象
     *
     * @param newAcquiredQty 新的已满足总量（不是增量）
     * @return 新的值对象，包含重新计算的待获取量
     */
    public MaterialPlanQuantity withAcquiredQty(BigDecimal newAcquiredQty) {
        if (newAcquiredQty == null || newAcquiredQty.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("已满足量不能为负数");
        }
        var newPendingQty = this.demandQty.subtract(newAcquiredQty);
        if (newPendingQty.compareTo(BigDecimal.ZERO) < 0) {
            newPendingQty = BigDecimal.ZERO;
        }
        return of(this.demandQty, newAcquiredQty, newPendingQty);
    }

    public boolean isEmpty() {
        return this.demandQty.compareTo(BigDecimal.ZERO) <= 0;
    }


    public boolean isPendingAll() {
        return this.acquiredQty.compareTo(BigDecimal.ZERO) <= 0
               && this.demandQty.compareTo(BigDecimal.ZERO) > 0;
    }

}
