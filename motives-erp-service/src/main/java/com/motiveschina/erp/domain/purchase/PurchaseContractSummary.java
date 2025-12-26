package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "purchase_contract_summary")
@Getter
@Setter
@FieldNameConstants
public class PurchaseContractSummary extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_id", nullable = false)
    private PurchaseContract purchaseContract;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_material_id")
    private SupplierMaterial supplierMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @Column(name = "supplier_material_color", length = 50)
    private String supplierMaterialColor;

    @Column(name = "supplier_material_size", length = 50)
    private String supplierMaterialSize;

    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(name = "sales_order_id")
    private Long salesOrderId;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Embedded
    private PurchaseContractFee fee = PurchaseContractFee.empty();

    public void calculateFee(BigDecimal taxRate) {
        if (this.quantity == null || this.price == null) {
            this.fee = PurchaseContractFee.empty();
            return;
        }

        if (this.fee == null) {
            this.fee = PurchaseContractFee.empty();
        }

        BigDecimal totalAmountWithTax = this.quantity.multiply(this.price);
        this.fee.calculateFromTotalAmountWithTax(totalAmountWithTax, taxRate);
    }

}

