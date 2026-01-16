package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.lang3.BooleanUtils;

import java.math.BigDecimal;

@Entity
@Table(name = "com_material")
@Getter
@Setter
@FieldNameConstants
public class Material extends AbstractDomainRoot {
    public final static int SCHEMA_V_1_0 = 1;
    public final static int SCHEMA_V_2_0 = 2;

    @Column(name = "schema_version")
    private int schemaVersion = SCHEMA_V_2_0;

    @Column(name = "code", length = 200, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialCategory category;

    @Column(name = "type", nullable = false)
    private String type;

    @Column(name = "path", length = 500)
    private String path;

    @Enumerated(EnumType.STRING)
    @Column(name = "nature", length = 20)
    private MaterialNature nature;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "supplier_material_no", length = 100)
    private String supplierMaterialNo;

    @Column(name = "internal_material_no", length = 100)
    private String internalMaterialNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", length = 20)
    private MaterialSource source;

    @Column(name = "purchase_unit", length = 50)
    private String purchaseUnit;

    @Column(name = "purchase_currency", length = 20)
    private String purchaseCurrency;

    @Column(name = "purchase_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchasePrice;

    @Column(name = "base_unit", length = 50)
    private String baseUnit;

    @Column(name = "invoice_name", length = 200)
    private String invoiceName;

    @Column(name = "customs_name", length = 200)
    private String customsName;

    @Column(name = "specification", length = 200)
    private String specification;

    @Column(name = "composition", length = 100)
    private String composition;

    @Column(name = "width", length = 100)
    private String width;

    @Column(name = "weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal weight;

    @Column(name = "conversion_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal conversionRate = BigDecimal.ONE;

    @Column(name = "remark")
    private String remark;

    @Column(name = "color", length = 100)
    private String color;

    @Column(name = "special_price", nullable = false)
    private Boolean specialPrice = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialStatus status = MaterialStatus.DRAFT;

    public void tidy() {
        if (this.schemaVersion== SCHEMA_V_2_0){
            this.code = String.format(
                "%d-%s-%s-%s-%d",
                this.category.getCode(),
                this.supplier.getId(),
                this.getSupplierMaterialNo(),
                this.getPurchaseCurrency(),
                BooleanUtils.isTrue(this.getSpecialPrice()) ? 1 : 0
            );
        }
    }

    public void enable() {
        this.status = MaterialStatus.ENABLED;
    }

    public void disable() {
        this.status = MaterialStatus.DISABLED;
    }

    public void submit() {
        this.status = MaterialStatus.ENABLED;
    }
}
