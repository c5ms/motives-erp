package com.motiveschina.erp.domain.customs.export;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.customs.export.ExportRequest;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "export_request_good")
@Getter
@Setter
@FieldNameConstants
public class ExportRequestGood extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "export_request_id")
    private ExportRequest exportRequest;

    @Column(name = "element_seq")
    private Integer elementSeq;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "customs_company", length = 200)
    private String customsCompany;

    @Column(name = "person_in_charge", length = 100)
    private String personInCharge;

    @Column(name = "domestic_source", length = 200)
    private String domesticSource;

    @Column(name = "warehouse_no", length = 100)
    private String warehouseNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "product_name", length = 500)
    private String productName;

    @Column(name = "product_code", length = 100)
    private String productCode;

    @Column(name = "po_no", length = 100)
    private String poNo;

    @Column(name = "roll_or_box_no", length = 200)
    private String rollOrBoxNo;

    @Column(name = "customs_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal customsQuantity;

    @Column(name = "packing_method", length = 200)
    private String packingMethod;

    @Column(name = "box_count")
    private Integer boxCount;

    @Column(name = "net_weight_kg", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal netWeightKg;

    @Column(name = "gross_weight_kg", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal grossWeightKg;

    @Column(name = "total_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalVolume;

    @Column(name = "composition", length = 500)
    private String composition;

    @Column(name = "color", length = 200)
    private String color;

    @Column(name = "material_width", length = 200)
    private String materialWidth;

    @Column(name = "product_spec", length = 500)
    private String productSpec;

    @Column(name = "gram_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal gramWeight;

    @Column(name = "unit", length = 50)
    private String unit;

    @Column(name = "hs_code", length = 50)
    private String hsCode;

    @Column(name = "customs_product_name", length = 500)
    private String customsProductName;

    @Column(name = "english_product_name", length = 500)
    private String englishProductName;

    @Column(name = "brand", length = 200)
    private String brand;

    @Column(name = "nonwoven_liner_manufacturer", length = 200)
    private String nonwovenLinerManufacturer;

    @Column(name = "woven_or_nonwoven", length = 100)
    private String wovenOrNonwoven;

    @Column(name = "filament_or_staple", length = 100)
    private String filamentOrStaple;

    @Column(name = "bleached_or_unbleached", length = 100)
    private String bleachedOrUnbleached;

    @Column(name = "processing_method", length = 200)
    private String processingMethod;

    @Column(name = "purchase_method", length = 100)
    private String purchaseMethod;

    @Column(name = "payment_method", length = 100)
    private String paymentMethod;

    @Column(name = "purchase_unit_price_with_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseUnitPriceWithTax;

    @Column(name = "unit_price_excluding_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPriceExcludingTax;

    @Column(name = "tax_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxRate;

    @Column(name = "export_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exportUnitPrice;

    @Column(name = "export_total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exportTotalAmount;

    @Column(name = "export_rebate_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exportRebateRate;

    @Column(name = "poids", length = 100)
    private String poids;

    @Column(name = "sea_shipment_detail_id")
    private Long seaShipmentDetailId;

    @Column(name = "hywl_id")
    private Long hywlId;

    @Column(name = "english_unit", length = 50)
    private String englishUnit;

    @Column(name = "export_usd_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exportUsdUnitPrice;

    @Column(name = "export_usd_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exportUsdAmount;

    @Lob
    @Column(name = "remark", columnDefinition = "text")
    private String remark;
}
