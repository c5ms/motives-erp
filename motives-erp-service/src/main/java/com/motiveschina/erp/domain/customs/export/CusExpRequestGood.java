package com.motiveschina.erp.domain.customs.export;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

// 出口报关货物信息
@Entity
@Table(name = "cus_exp_request_good")
@Getter
@Setter
@FieldNameConstants
public class CusExpRequestGood extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cus_exp_request_id")
    private CusExpRequest cusExpRequest;

    @Column(name = "bulk_shipment_id")
    private Long bulkShipmentId;

    @Column(name = "element_seq")
    private Integer elementSeq;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 报关公司名称
    @Column(name = "customs_company", length = 200)
    private String customsCompany;

    // 国内货源地
    @Column(name = "domestic_source", length = 200)
    private String domesticSource;

    // 仓库编号
    @Column(name = "warehouse_no", length = 100)
    private String warehouseNo;

    // 工厂信息
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    // 卷号或箱号
    @Column(name = "roll_or_box_no", length = 200)
    private String rollOrBoxNo;

    // 报关数量
    @Column(name = "customs_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal customsQuantity;

    // 包装方式
    @Column(name = "packing_method", length = 200)
    private String packingMethod;

    // 箱数
    @Column(name = "box_count")
    private Integer boxCount;

    // 净重(KG)
    @Column(name = "net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal netWeight;

    // 毛重(KG)
    @Column(name = "gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal grossWeight;

    // 总体积
    @Column(name = "total_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalVolume;

    // 计量单位
    @Column(name = "unit", length = 50)
    private String unit;

    // HS编码
    @Column(name = "hs_code", length = 100)
    private String hsCode;

    // 报关产品名称
    @Column(name = "customs_product_name", length = 500)
    private String customsProductName;

    // 英文产品名称
    @Column(name = "english_product_name", length = 500)
    private String englishProductName;

    // 采购方式
    @Column(name = "purchase_method", length = 100)
    private String purchaseMethod;

    // 付款方式
    @Column(name = "payment_method", length = 100)
    private String paymentMethod;

    // 出口单价
    @Column(name = "export_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exportUnitPrice;

    // 出口总金额
    @Column(name = "export_total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exportTotalAmount;

    // 出口退税率
    @Column(name = "export_rebate_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exportRebateRate;

    // 英文计量单位
    @Column(name = "english_unit", length = 50)
    private String englishUnit;

    // 出口美元单价
    @Column(name = "export_usd_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exportUsdUnitPrice;

    // 出口美元金额
    @Column(name = "export_usd_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exportUsdAmount;

    @Lob
    @Column(name = "remark", columnDefinition = "text")
    private String remark;
}
