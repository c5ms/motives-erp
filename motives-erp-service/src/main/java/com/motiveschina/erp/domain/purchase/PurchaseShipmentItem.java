package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "purchase_shipment_item")
@Getter
@Setter
@FieldNameConstants
public class PurchaseShipmentItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_shipment_id", nullable = false)
    private PurchaseShipment purchaseShipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_item_id", nullable = false)
    private PurchaseContractItem purchaseContractItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_material_id")
    private SupplierMaterial supplierMaterial;

    @Column(name = "qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal qty = BigDecimal.ZERO;

    @Column(name = "remark", length = 500)
    private String remark;
}

