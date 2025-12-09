package com.motiveschina.erp.domain.plan;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Embeddable
@Getter
@Setter
public class MaterialRequirementQuantity {

    /**
     * 需求数量
     */
    @Column(name = "demand_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.valueOf(0);

    /**
     * 已满足量
     */
    @Column(name = "acquired_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal acquiredQty = BigDecimal.valueOf(0);

    /**
     * 待获取量
     */
    @Column(name = "pending_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal pendingQty = BigDecimal.valueOf(0);

    public static MaterialRequirementQuantity empty() {
        return new MaterialRequirementQuantity();
    }

    public static MaterialRequirementQuantity ofDemand(BigDecimal demandQty) {
        return of(demandQty, BigDecimal.valueOf(0), demandQty);
    }

    public static MaterialRequirementQuantity of(BigDecimal demandQty, BigDecimal acquiredQty, BigDecimal pendingQty) {
        var purchaseQuantity = new MaterialRequirementQuantity();
        purchaseQuantity.setDemandQty(demandQty);
        purchaseQuantity.setAcquiredQty(acquiredQty);
        purchaseQuantity.setPendingQty(pendingQty);
        return purchaseQuantity;

    }

    public MaterialRequirementQuantity withAcquired(BigDecimal quantity) {
        var demandQty = this.demandQty;
        var pendingQty = demandQty.subtract(quantity);
        if (pendingQty.compareTo(BigDecimal.ZERO) < 0) {
            pendingQty = BigDecimal.ZERO;
        }
        return of(demandQty, acquiredQty, pendingQty);
    }
}
