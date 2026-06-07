package com.motiveschina.erp.domain.shipment.singlewindow;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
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

    /**
     * 征免方式
     */
    @Column(name = "duty_mode", length = 2)
    private String dutyMode;

    /**
     * 用途
     */
    @Column(name = "use_to", length = 4)
    private String useTo;

    /**
     * 料号
     */
    @Column(name = "material_no", length = 30)
    private String materialNo;

    /**
     * 备案序号
     */
    @Column(name = "register_no", length = 100, nullable = false)
    private String registerNo;

    /**
     * 商品项号
     */
    @Column(name = "gds_no")
    private Integer gdsNo;

    /**
     * 商品编号
     */
    @Column(name = "gds_hs_code", length = 20)
    private String gdsHsCode;

    /**
     * 商品名称
     */
    @Column(name = "gds_name", length = 710)
    private String gdsName;

    /**
     * 商品名称（外文）
     */
    @Column(name = "gds_name_en", length = 710)
    private String gdsNameEn;

    /**
     * 规格型号描述
     */
    @Column(name = "gds_model_desc", length = 1000)
    private String gdsModelDesc;

    /**
     * 毛重量
     */
    @Column(name = "gds_gross_wt", precision = 19, scale = 5)
    private BigDecimal gdsGrossWt;

    /**
     * 净重量
     */
    @Column(name = "gds_net_wt", precision = 19, scale = 5)
    private BigDecimal gdsNetWt;

    /**
     * 申报数量
     */
    @Column(name = "decl_qty", precision = 19, scale = 5)
    private BigDecimal declQty;

    /**
     * 申报件数
     */
    @Column(name = "decl_package_qty", precision = 19, scale = 5)
    private BigDecimal declPackageQty;

    /**
     * 申报计量单位
     */
    @Column(name = "decl_unit", length = 6)
    private String declUnit;

    /**
     * 申报币制
     */
    @Column(name = "decl_curr", length = 6)
    private String declCurr;

    /**
     * 申报单价
     */
    @Column(name = "decl_price", precision = 19, scale = 4)
    private BigDecimal declPrice;

    /**
     * 申报总价
     */
    @Column(name = "decl_price_total", precision = 19, scale = 2)
    private BigDecimal declPriceTotal;

    /**
     * 法定第一数量
     */
    @Column(name = "law_first_qty", precision = 19, scale = 5)
    private BigDecimal lawFirstQty;

    /**
     * 法定第二数量
     */
    @Column(name = "law_second_qty", precision = 19, scale = 5)
    private BigDecimal lawSecondQty;

    /**
     * 法定第一计量单位
     */
    @Column(name = "law_first_unit", length = 10)
    private String lawFirstUnit;

    /**
     * 法定第二计量单位
     */
    @Column(name = "law_second_unit", length = 10)
    private String lawSecondUnit;

    /**
     * 原产国
     */
    @Column(name = "origin_country", length = 6)
    private String originCountry;

    /**
     * 原产地
     */
    @Column(name = "origin_place_code", length = 100)
    private String originPlaceCode;

    /**
     * 最终目的国
     */
    @Column(name = "dest_country", length = 100)
    private String destCountry;

    /**
     * 境内目的地
     */
    @Column(name = "dest_place_code", length = 100)
    private String destPlaceCode;

    /**
     * 目的地代码
     */
    @Column(name = "dest_code", length = 100)
    private String destCode;

    /**
     * 备注
     */
    @Column(name = "remark", length = 255)
    private String remark;

    /**
     * 检验检疫名称
     */
    @Column(name = "gds_name_ciq", length = 710)
    private String gdsNameCiq;

    /**
     * 检验检疫代码
     */
    @Column(name = "gds_code_ciq", length = 3)
    private String gdsCodeCiq;

    /**
     * 检验检疫属性
     */
    @Column(name = "gds_attr_ciq", length = 1024)
    private String gdsAttrCiq;

    /**
     * 成份/原料/组份
     */
    @Column(name = "stuff", length = 255)
    private String stuff;

    /**
     * 产品有效期
     */
    @Column(name = "prod_valid_dt", length = 255)
    private String prodValidDt;

    /**
     * 产品保质期 (天)
     */
    @Column(name = "prod_qgp", length = 255)
    private String prodQgp;

    /**
     * 境外生产企业
     */
    @Column(name = "eng_man_ent_cnm", length = 255)
    private String engManEntCnm;

    /**
     * 货物规格
     */
    @Column(name = "goods_spec", length = 255)
    private String goodsSpec;

    /**
     * 货物型号
     */
    @Column(name = "goods_model", length = 255)
    private String goodsModel;

    /**
     * 货物品牌
     */
    @Column(name = "goods_brand", length = 255)
    private String goodsBrand;

    /**
     * 生产日期
     */
    @Column(name = "produce_date", length = 255)
    private String produceDate;

    /**
     * 生产批次
     */
    @Column(name = "prod_batch_no", length = 255)
    private String prodBatchNo;

    /**
     * 合法捕捞产品通关证明
     */
    @Column(name = "license_docus_u", length = 255)
    private String licenseDocusU;

    /**
     * 原产地证明项号
     */
    @Column(name = "eco_gno", length = 10)
    private String ecoGNo;

    /**
     * 款式ID
     */
    @Column(name = "style_id")
    private Long styleId;

    /**
     * 物料ID
     */
    @Column(name = "material_id")
    private Long materialId;
}
