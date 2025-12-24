package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "purchase_delivery_notes_item")
@Getter
@Setter
@FieldNameConstants
public class PurchaseDeliveryNotesItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_delivery_notes_id", nullable = false)
    private PurchaseDeliveryNotes purchaseDeliveryNotes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_item_id", nullable = false)
    private PurchaseContractItem purchaseContractItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_material_id")
    private SupplierMaterial supplierMaterial;

    @Column(name = "supplier_product_no", length = 100)
    private String supplierProductNo;

    @Column(name = "color", length = 50)
    private String color;

    @Column(name = "specification", length = 100)
    private String specification;

    @Column(name = "composition", length = 100)
    private String composition;

    @Column(name = "base_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal baseQty = BigDecimal.ZERO;

    @Column(name = "qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal qty = BigDecimal.ZERO;

    @Column(name = "conversion_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal conversionRate = BigDecimal.ONE;

    @Column(name = "remark", length = 500)
    private String remark;
}

