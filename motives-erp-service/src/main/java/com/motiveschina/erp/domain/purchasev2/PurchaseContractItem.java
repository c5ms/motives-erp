package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "purchase_contract_item")
@Getter
@Setter
@FieldNameConstants
public class PurchaseContractItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_id", nullable = false)
    private PurchaseContract contract;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_material_id")
    private SupplierMaterial supplierMaterial;

    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal price = BigDecimal.ZERO;

    @Transient
    private String unitLabel;

    @Embedded
    private PurchaseFee purchaseFee = PurchaseFee.empty();

    public void tidy() {
        if (this.quantity == null || this.price == null) {
            this.purchaseFee = PurchaseFee.empty();
            return;
        }
        if (this.purchaseFee == null) {
            this.purchaseFee = PurchaseFee.empty();
        }
        BigDecimal totalAmountWithTax = this.quantity.multiply(this.price)
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        this.purchaseFee.calculateFromTotalAmountWithTax(totalAmountWithTax, null);
    }

    public void calculateFee(BigDecimal taxRate) {
        if (this.quantity == null || this.price == null) {
            this.purchaseFee = PurchaseFee.empty();
            return;
        }
        if (this.purchaseFee == null) {
            this.purchaseFee = PurchaseFee.empty();
        }
        BigDecimal totalAmountWithTax = this.quantity.multiply(this.price);
        this.purchaseFee.calculateFromTotalAmountWithTax(totalAmountWithTax, taxRate);
    }
}

