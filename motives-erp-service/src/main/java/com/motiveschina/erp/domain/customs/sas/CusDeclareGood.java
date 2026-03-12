package com.motiveschina.erp.domain.customs.sas;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 报关单表体项
 */
@Entity
@Table(name = "cus_declare_good")
@Getter
@Setter
@FieldNameConstants
public class CusDeclareGood extends AbstractDomainRoot {

    @ManyToOne
    @JoinColumn(name = "head_uuid")
    private CusDeclareHead cusDeclareHead;

    /** 征免方式 */
    @Column(name = "DUTY_MODE", length = 2)
    private String dutyMode;

    /** 用途 */
    @Column(name = "USE_TO", length = 4)
    private String useTo;

    /** 料号 */
    @Column(name = "MATERIAL_NO", length = 30)
    private String materialNo;

    /** 备案序号 */
    @Column(name = "REGISTER_NO", length = 100, nullable = false)
    private String registerNo;

    /** 商品项号 */
    @Column(name = "GDS_NO")
    private Integer gdsNo;

    /** 商品编号 */
    @Column(name = "GDS_HS_CODE", length = 20)
    private String gdsHsCode;

    /** 商品名称 */
    @Column(name = "GDS_NAME", length = 710)
    private String gdsName;

    /** 商品名称（外文） */
    @Column(name = "GDS_NAME_EN", length = 710)
    private String gdsNameEn;

    /** 规格型号描述 */
    @Column(name = "GDS_MODEL_DESC", length = 255)
    private String gdsModelDesc;

    /** 毛重量 */
    @Column(name = "GDS_GROSS_WT", precision = 19, scale = 5)
    private BigDecimal gdsGrossWt;

    /** 净重量 */
    @Column(name = "GDS_NET_WT", precision = 19, scale = 5)
    private BigDecimal gdsNetWt;

    /** 申报数量 */
    @Column(name = "DECL_QTY", precision = 19, scale = 5)
    private BigDecimal declQty;

    /** 申报件数 */
    @Column(name = "DECL_PACKAGE_QTY", precision = 19, scale = 5)
    private BigDecimal declPackageQty;

    /** 申报计量单位 */
    @Column(name = "DECL_UNIT", length = 6)
    private String declUnit;

    /** 申报币制 */
    @Column(name = "DECL_CURR", length = 6)
    private String declCurr;

    /** 申报单价 */
    @Column(name = "DECL_PRICE", precision = 19, scale = 4)
    private BigDecimal declPrice;

    /** 申报总价 */
    @Column(name = "DECL_PRICE_TOTAL", precision = 19, scale = 2)
    private BigDecimal declPriceTotal;

    /** 法定第一数量 */
    @Column(name = "LAW_FIRST_QTY", precision = 19, scale = 5)
    private BigDecimal lawFirstQty;

    /** 法定第二数量 */
    @Column(name = "LAW_SECOND_QTY", precision = 19, scale = 5)
    private BigDecimal lawSecondQty;

    /** 法定第一计量单位 */
    @Column(name = "LAW_FIRST_UNIT", length = 10)
    private String lawFirstUnit;

    /** 法定第二计量单位 */
    @Column(name = "LAW_SECOND_UNIT", length = 10)
    private String lawSecondUnit;

    /** 原产国 */
    @Column(name = "ORIGIN_COUNTRY", length = 6)
    private String originCountry;

    /** 原产地 */
    @Column(name = "ORIGIN_PLACE_CODE", length = 100)
    private String originPlaceCode;

    /** 最终目的国 */
    @Column(name = "DEST_COUNTRY", length = 100)
    private String destCountry;

    /** 境内目的地 */
    @Column(name = "DEST_PLACE_CODE", length = 100)
    private String destPlaceCode;

    /** 目的地代码 */
    @Column(name = "DEST_CODE", length = 100)
    private String destCode;

    /** 备注 */
    @Column(name = "REMARK", length = 255)
    private String remark;

    /** 检验检疫名称 */
    @Column(name = "GDS_NAME_CIQ", length = 710)
    private String gdsNameCiq;

    /** 检验检疫代码 */
    @Column(name = "GDS_CODE_CIQ", length = 3)
    private String gdsCodeCiq;

    /** 检验检疫属性 */
    @Column(name = "GDS_ATTR_CIQ", length = 1024)
    private String gdsAttrCiq;

    /** 成份/原料/组份 */
    @Column(name = "STUFF", length = 255)
    private String stuff;

    /** 产品有效期 */
    @Column(name = "PROD_VALID_DT", length = 255)
    private String prodValidDt;

    /** 产品保质期 (天) */
    @Column(name = "PROD_QGP", length = 255)
    private String prodQgp;

    /** 境外生产企业 */
    @Column(name = "ENG_MAN_ENT_CNM", length = 255)
    private String engManEntCnm;

    /** 货物规格 */
    @Column(name = "GOODS_SPEC", length = 255)
    private String goodsSpec;

    /** 货物型号 */
    @Column(name = "GOODS_MODEL", length = 255)
    private String goodsModel;

    /** 货物品牌 */
    @Column(name = "GOODS_BRAND", length = 255)
    private String goodsBrand;

    /** 生产日期 */
    @Column(name = "PRODUCE_DATE", length = 255)
    private String produceDate;

    /** 生产批次 */
    @Column(name = "PROD_BATCH_NO", length = 255)
    private String prodBatchNo;

    /** 合法捕捞产品通关证明 */
    @Column(name = "LICENSE_DOCUS_U", length = 255)
    private String licenseDocusU;

    /** 原产地证明项号 */
    @Column(name = "ECO_GNO", length = 10)
    private String ecoGNo;
}
