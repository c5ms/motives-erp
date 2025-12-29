package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.domain.common.material.support.SupplierMaterialPriceConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "com_supplier_material")
@Getter
@Setter
@FieldNameConstants
public class SupplierMaterial extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private MaterialCategory category;

    @Column(name = "type", nullable = false, length = 100)
    private String type;

    @Column(name = "material_id")
    private Long materialId;

    @Column(name = "supplier_id")
    private Long supplierId;

    @Column(name = "supplier_product_no", nullable = false, length = 100)
    private String supplierProductNo;

    @Column(name = "internal_product_no", length = 100)
    private String internalProductNo;

    @Column(name = "unit", length = 50)
    private String unit;

    @Column(name = "invoice_name", length = 200)
    private String invoiceName;

    @Column(name = "customs_name", length = 200)
    private String customsName;

    // ------------------------------------------------------------------------
    @Column(name = "specification", length = 200)
    private String specification;

    @Column(name = "composition", length = 100)
    private String composition;

    @Column(name = "color", length = 50)
    private String color;

    @Column(name = "width", length = 50)
    private String width;

    @Column(name = "gram_weight", precision = 18, scale = 8)
    private BigDecimal gramWeight;

    @Column(name = "yarn_count", length = 50)
    private String yarnCount;

    @Column(name = "density", length = 50)
    private String density;

    // ------------------------------------------------------------------------

    @Column(name = "conversion_rate", precision = 18, scale = 8)
    private BigDecimal conversionRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SupplierMaterialStatus status = SupplierMaterialStatus.DRAFT;

    @Convert(converter = SupplierMaterialPriceConverter.class)
    @Column(name = "default_price", columnDefinition = "JSON")
    private SupplierMaterialPrice defaultPrice;

    @Convert(converter = SupplierMaterialPriceConverter.class)
    @Column(name = "latest_price", columnDefinition = "JSON")
    private SupplierMaterialPrice latestPrice;

    public void enable() {
        AssertionUtils.must(this.status == SupplierMaterialStatus.DISABLED, INVALID_STATUS);
        this.status = SupplierMaterialStatus.ENABLED;
    }

    public void disable() {
        AssertionUtils.must(this.status == SupplierMaterialStatus.ENABLED, INVALID_STATUS);
        this.status = SupplierMaterialStatus.DISABLED;
    }

    public void submit() {
        AssertionUtils.must(this.status == SupplierMaterialStatus.DRAFT, INVALID_STATUS);
        this.status = SupplierMaterialStatus.ENABLED;
    }

    public void setLatestPrice(String currency, BigDecimal unitPrice, LocalDate date) {
        this.latestPrice = SupplierMaterialPrice.builder()
            .currency(currency)
            .unitPrice(unitPrice)
            .date(date)
            .build();
    }

    public void setDefaultPrice(SupplierMaterialPrice defaultPrice) {
        this.defaultPrice = defaultPrice;
        // 如果最新价格为空，则将默认价格复制到最新价格
        if (this.latestPrice == null && defaultPrice != null) {
            this.latestPrice = SupplierMaterialPrice.builder()
                .currency(defaultPrice.getCurrency())
                .unitPrice(defaultPrice.getUnitPrice())
                .date(defaultPrice.getDate())
                .build();
        }
    }
}
