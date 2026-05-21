package com.motiveschina.erp.domain.sys.material;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrder;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "sys_material")
@Getter
@Setter
@FieldNameConstants
public class Material extends AbstractDomainRoot {

    public static final int SCHEMA_V_1_0 = 1;
    public static final int SCHEMA_V_2_0 = 2;

    @Column(name = "schema_version")
    private int schemaVersion = SCHEMA_V_2_0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialStatus status = MaterialStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialCategory category;

    @Column(name = "code", length = 200, unique = true)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id")
    private MaterialType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "nature", length = 20)
    private MaterialNature nature;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "supplier_article", length = 100)
    private String supplierArticle;

    @Column(name = "internal_article", length = 100)
    private String internalArticle;

    @Column(name = "customer_article", length = 100)
    private String customerArticle;

    @Column(name = "is_customer_specified", columnDefinition = "boolean default false")
    private Boolean isCustomerSpecified = false;

    @Column(name = "purchase_unit", length = 50)
    private String purchaseUnit;

    @Column(name = "purchase_currency", length = 20)
    private String purchaseCurrency;

    @Column(name = "base_unit", length = 50)
    private String baseUnit;

    @Column(name = "invoice_name", length = 200)
    private String invoiceName;

    @Column(name = "technique", length = 200)
    private String technique;

    @Column(name = "construction", length = 100)
    private String construction;

    @Column(name = "density", length = 100)
    private String density;

    @Column(name = "composition", length = 100)
    private String composition;

    @Column(name = "composition_en", length = 200)
    private String compositionEn;

    @Column(name = "invoice_name_en", length = 300)
    private String invoiceNameEn;

    @Column(name = "specification", length = 100)
    private String specification;

    @Column(name = "weight")
    private String weight;

    @Column(name = "conversion_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal conversionRate = BigDecimal.ONE;

    @Column(name = "minimum_order_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal minimumOrderQuantity;

    @Column(name = "production_cycle_days")
    private Integer productionCycleDays;

    @Column(name = "remark")
    private String remark;

    @Column(name = "color", length = 100)
    private String color;

    @Column(name = "color_en", length = 100)
    private String colorEn;

    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(name = "special_price")
    private Boolean specialPrice = false;

    @Column(name = "exclusive_price")
    private Boolean exclusivePrice = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_dev_order_id")
    private MaterialDevOrder materialDevOrder;

    /**
     * HS编码
     */
    @Column(name = "hs_code", length = 20)
    private String hsCode;

    /**
     * 规格型号描述（申报要素）
     */
    @Column(name = "gds_model_desc", length = 1000)
    private String gdsModelDesc;

    /**
     * 报关单位
     */
    @Column(name = "customs_unit", length = 20)
    private String customsUnit;

    /**
     * 境内货源地
     */
    @Column(name = "domestic_source", length = 200)
    private String domesticSource;

    /**
     * 报关信息更新时间
     */
    @Column(name = "customs_at")
    private java.time.LocalDateTime customsAt;

    public void enable() {
        this.status = MaterialStatus.ENABLED;
    }

    public void disable() {
        this.status = MaterialStatus.DISABLED;
    }

    public void bindToDevOrder(MaterialDevOrder devOrder) {
        AssertionUtils.must(this.materialDevOrder == null || Objects.equals(this.materialDevOrder.getId(), devOrder.getId()),
            "该物料已被其他开发单绑定");
        this.materialDevOrder = devOrder;
    }

    public void unbindFromDevOrder() {
        this.materialDevOrder = null;
    }

}
