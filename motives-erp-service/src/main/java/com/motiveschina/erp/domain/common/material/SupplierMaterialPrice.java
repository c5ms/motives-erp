package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "com_supplier_material_price")
@Getter
@Setter
@FieldNameConstants
public class SupplierMaterialPrice extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_material_id")
    private SupplierMaterial supplierMaterial;

    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal price;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "enabled")
    private Boolean enabled = true;

    @Column(name = "enabled_date")
    private LocalDate enabledDate;

    @Column(name = "register_date")
    private LocalDate registerDate;

    public void enable() {
        this.enabled = true;
        this.enabledDate = LocalDate.now();
    }

    public void disable() {
        this.enabled = false;
    }
}
