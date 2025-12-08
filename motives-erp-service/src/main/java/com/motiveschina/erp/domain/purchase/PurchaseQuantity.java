package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Embeddable
@Getter
@Setter
public class PurchaseQuantity {

    /**
     * 需求数量
     */
    @Column(name = "demand_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.valueOf(0);

    /**
     * 已获取数量
     */
    @Column(name = "acquired_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal acquiredQty = BigDecimal.valueOf(0);

    /**
     * 可采数量
     */
    @Column(name = "purchasable_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchasableQty = BigDecimal.valueOf(0);

    public static PurchaseQuantity empty() {
        return new PurchaseQuantity();
    }

    public static PurchaseQuantity of(BigDecimal demandQty, BigDecimal acquiredQty, BigDecimal purchasableQty) {
        var purchaseQuantity = new PurchaseQuantity();
        purchaseQuantity.setDemandQty(demandQty);
        purchaseQuantity.setAcquiredQty(acquiredQty);
        purchaseQuantity.setPurchasableQty(purchasableQty);
        return purchaseQuantity;

    }
}
