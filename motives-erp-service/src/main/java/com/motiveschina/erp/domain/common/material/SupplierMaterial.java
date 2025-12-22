package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.domain.common.material.support.SupplierMaterialPriceConverter;
import com.motiveschina.erp.domain.common.material.support.SupplierMaterialPriceListConverter;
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
import java.util.ArrayList;
import java.util.List;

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

    @Column(name = "material_id")
    private Long materialId;

    @Column(name = "subcategory", nullable = false, length = 100)
    private String subcategory;

    @Column(name = "supplier_id")
    private Long supplierId;

    @Column(name = "supplier_product_no", nullable = false, length = 100)
    private String supplierProductNo;

    @Column(name = "internal_product_no", length = 100)
    private String internalProductNo;

    @Column(name = "currency", length = 50)
    private String currency;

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

    // ------------------------------------------------------------------------

    @Column(name = "conversion_rate", precision = 18, scale = 8)
    private BigDecimal conversionRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SupplierMaterialStatus status = SupplierMaterialStatus.DRAFT;

    @Convert(converter = SupplierMaterialPriceListConverter.class)
    @Column(name = "prices", columnDefinition = "JSON")
    private List<SupplierMaterialPrice> prices = new ArrayList<>();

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

    public void registerPrice(String currency, BigDecimal unitPrice, LocalDate date) {
        if (prices == null) {
            prices = new ArrayList<>();
        }
        prices.removeIf(p -> currency.equals(p.getCurrency()));
        var price = SupplierMaterialPrice.builder()
            .currency(currency)
            .unitPrice(unitPrice)
            .date(date)
            .build();
        prices.add(price);
        this.latestPrice = price;
    }
}
