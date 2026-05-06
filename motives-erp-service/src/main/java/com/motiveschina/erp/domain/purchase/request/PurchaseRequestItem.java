package com.motiveschina.erp.domain.purchase.request;

import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Table(name = "purchase_request_item")
@Entity
@Getter
@Setter
@FieldNameConstants
public class PurchaseRequestItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private PurchaseRequest request;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialCategory category;

    @ManyToOne
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "quantity", precision = 18, scale = 8)
    private java.math.BigDecimal quantity;

    @Column(name = "remark", length = 500)
    private String remark;

}
