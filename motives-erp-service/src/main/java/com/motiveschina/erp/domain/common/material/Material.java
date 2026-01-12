package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "com_material")
@Getter
@Setter
@FieldNameConstants
public class Material extends AbstractDomainRoot {

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private MaterialCategory category;

    @Column(name = "type", nullable = false, length = 100)
    private String type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "supplier_material_no", nullable = false, length = 100)
    private String supplierMaterialNo;

    @Column(name = "internal_material_no", length = 100)
    private String internalMaterialNo;

    @Column(name = "customer_material_no", length = 100)
    private String customerMaterialNo;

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

    @Column(name = "width", length = 50)
    private String width;

    @Column(name = "weight",  precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal weight;

    @Column(name = "conversion_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal conversionRate=BigDecimal.ONE;

    @Column(name = "remark")
    private String remark;

    @Column(name = "color", length = 100)
    private String color;

    @Column(name = "special_price", nullable = false)
    private Boolean specialPrice = false;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "material")
    private List<MaterialPrice> prices = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MaterialStatus status = MaterialStatus.DRAFT;

    public void enable() {
        this.status = MaterialStatus.ENABLED;
    }

    public void disable() {
        this.status = MaterialStatus.DISABLED;
    }

    public void submit() {
        this.status = MaterialStatus.ENABLED;
    }

    public void enablePrice(Long priceId) {
        for (MaterialPrice materialPrice : this.prices) {
            materialPrice.disable();
        }
        for (MaterialPrice materialPrice : this.prices) {
            if (materialPrice.hasTheSameId(priceId)) {
                materialPrice.enable();
                this.purchasePrice = materialPrice.getPrice();
            }
        }
    }
}
