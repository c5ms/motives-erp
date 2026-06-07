package com.motiveschina.erp.domain.shipment.singlewindow;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 报关单表头
 */
@Entity
@Table(name = "cus_declare_head")
@Getter
@Setter
@FieldNameConstants
public class CusDeclareHead extends AbstractDomainRoot {

    /**
     * 关务受理ID（直接关联关务受理）
     */
    @Column(name = "customs_acceptance_id")
    private Long customsAcceptanceId;

    /**
     * 录入单位名称
     */
    @Column(name = "input_etps_name", length = 255)
    private String inputEtpsName;

    /**
     * 录入企业 10 位海关编号
     */
    @Column(name = "input_etps_code", length = 18)
    private String inputEtpsCode;

    /**
     * 录入企业 18 位社会统一编码
     */
    @Column(name = "input_etps_code_scc", length = 10)
    private String inputEtpsCodeScc;

    /**
     * 申报企业名称
     */
    @Column(name = "dcl_etps_name", length = 255)
    private String dclEtpsName;

    /**
     * 申报企业 10 位海关编号
     */
    @Column(name = "dcl_etps_code", length = 10)
    private String dclEtpsCode;

    /**
     * 申报企业 18 位社会统一编码
     */
    @Column(name = "dcl_etps_code_sccd", length = 18)
    private String dclEtpsCodeSccd;

    /**
     * 申报单位检验检疫编码
     */
    @Column(name = "dcl_etps_code_ciq", length = 20)
    private String dclEtpsCodeCiq;

    /**
     * 录入人名称
     */
    @Column(name = "input_er_name", length = 64)
    private String inputErName;

    /**
     * 申报人标识
     */
    @Column(name = "declare_er_id", length = 40)
    private String declareErId;

    /**
     * 申报人员姓名
     */
    @Column(name = "declare_er_name", length = 100)
    private String declareErName;

    /**
     * 申报人 IC 卡号
     */
    @Column(name = "declare_er_card", length = 20)
    private String declareErCard;

    /**
     * 境内收发货人名称
     */
    @Column(name = "trade_name", length = 140)
    private String tradeName;

    /**
     * 境内收发货人名称（外文）
     */
    @Column(name = "trade_name_en", length = 800)
    private String tradeNameEn;

    /**
     * 境内收发货人 10 位海关编号
     */
    @Column(name = "trade_code", length = 100)
    private String tradeCode;

    /**
     * 境内收发货人检验检疫编码
     */
    @Column(name = "trade_code_ciq", length = 20)
    private String tradeCodeCiq;

    /**
     * 境内收发货人 18 位社会统一编码
     */
    @Column(name = "trade_code_scc", length = 36)
    private String tradeCodeScc;

    /**
     * 境外收货人代码
     */
    @Column(name = "overseas_consignee_code", length = 40)
    private String overseasConsigneeCode;

    /**
     * 境外收货人名称
     */
    @Column(name = "overseas_consignee_name", length = 300)
    private String overseasConsigneeName;

    /**
     * 境外收货人名称 (外文)
     */
    @Column(name = "overseas_consignee_name_en", length = 800)
    private String overseasConsigneeNameEn;

    /**
     * 境外收货人地址
     */
    @Column(name = "overseas_consignee_address", length = 200)
    private String overseasConsigneeAddress;

    /**
     * 境外发货人代码
     */
    @Column(name = "overseas_consignor_code", length = 40)
    private String overseasConsignorCode;

    /**
     * 境外发货人名称
     */
    @Column(name = "overseas_consignor_name", length = 300)
    private String overseasConsignorName;

    /**
     * 境外发货人名称（外文）
     */
    @Column(name = "overseas_consignor_name_en", length = 200)
    private String overseasConsignorNameEn;

    /**
     * 境外发货人地址
     */
    @Column(name = "overseas_consignor_address", length = 200)
    private String overseasConsignorAddress;

    /**
     * 备案号 (账册号)
     */
    @Column(name = "manual_no", length = 64)
    private String manualNo;

    /**
     * 关联备案号 (账册号)
     */
    @Column(name = "rlt_manual_no", length = 64)
    private String rltManualNo;

    /**
     * 申报地海关
     */
    @Column(name = "custom_master", length = 4)
    private String customMaster;

    /**
     * 进出境海关
     */
    @Column(name = "ie_custom", length = 4)
    private String ieCustom;

    /**
     * 进出口日期
     */
    @Column(name = "ie_date", length = 16)
    private String ieDate;

    /**
     * 进出口标志
     */
    @Column(name = "ie_flag", length = 2)
    private String ieFlag;

    /**
     * 许可证编号
     */
    @Column(name = "license_no", length = 40)
    private String licenseNo;

    /**
     * 合同号
     */
    @Column(name = "contr_no", length = 400)
    private String contrNo;

    /**
     * 批准文号 (外汇核销单号)
     */
    @Column(name = "appr_no", length = 64)
    private String apprNo;

    /**
     * 标记唛码
     */
    @Column(name = "mark_no", length = 1000)
    private String markNo;

    /**
     * 贸易国别
     */
    @Column(name = "trade_area_code", length = 6)
    private String tradeAreaCode;

    /**
     * 成交方式代码
     */
    @Column(name = "trans_mode", length = 10)
    private String transMode;

    /**
     * 征免性质代码
     */
    @Column(name = "cut_mode", length = 6)
    private String cutMode;

    /**
     * 检验检疫受理机关
     */
    @Column(name = "ciq_org_code", length = 20)
    private String ciqOrgCode;

    /**
     * 检验检疫领证机关
     */
    @Column(name = "ciq_vsa_org_code", length = 20)
    private String ciqVsaOrgCode;

    /**
     * 检验检疫口岸检验检疫机关
     */
    @Column(name = "ciq_insp_org_code", length = 20)
    private String ciqInspOrgCode;

    /**
     * 检验检疫目的地检验检疫机关
     */
    @Column(name = "ciq_purp_org_code", length = 20)
    private String ciqPurpOrgCode;

    /**
     * 包装种类
     */
    @Column(name = "wrap_type", length = 4)
    private String wrapType;

    /**
     * 件数
     */
    @Column(name = "pack_nm")
    private BigDecimal packNm;

    /**
     * 毛重
     */
    @Column(name = "gross_wet")
    private BigDecimal grossWet;

    /**
     * 净重
     */
    @Column(name = "net_wt")
    private BigDecimal netWt;

    /**
     * 运输方式代码
     */
    @Column(name = "traf_mode", length = 6)
    private String trafMode;

    /**
     * 运输工具名称
     */
    @Column(name = "traf_name", length = 400)
    private String trafName;

    /**
     * 航次号
     */
    @Column(name = "voy_no", length = 100)
    private String voyNo;

    /**
     * 提单号
     */
    @Column(name = "bill_no", length = 64)
    private String billNo;

    /**
     * 监管方式代码
     */
    @Column(name = "supe_mode", length = 6)
    private String supeMode;

    /**
     * 存放地点
     */
    @Column(name = "goods_place", length = 400)
    private String goodsPlace;

    /**
     * 保税/监管场地
     */
    @Column(name = "bon_no", length = 50)
    private String bonNo;

    /**
     * 启运日期
     */
    @Column(name = "desp_date", length = 16)
    private String despDate;

    /**
     * 启运国/运抵国
     */
    @Column(name = "trade_country", length = 6)
    private String tradeCountry;

    /**
     * 经停港/指运港
     */
    @Column(name = "distinate_port", length = 12)
    private String distinatePort;

    /**
     * 入境/出境口岸代码
     */
    @Column(name = "enty_port_code", length = 16)
    private String entyPortCode;

    /**
     * 启运港代码 (进口独有)
     */
    @Column(name = "desp_port_code", length = 16)
    private String despPortCode;

    /**
     * 运费币制
     */
    @Column(name = "fee_curr", length = 6)
    private String feeCurr;

    /**
     * 运费标记
     */
    @Column(name = "fee_mark", length = 10)
    private String feeMark;

    /**
     * 运费／率
     */
    @Column(name = "fee_rate")
    private BigDecimal feeRate;

    /**
     * 保险费币制
     */
    @Column(name = "insur_curr", length = 6)
    private String insurCurr;

    /**
     * 保险费标记
     */
    @Column(name = "insur_mark", length = 2)
    private String insurMark;

    /**
     * 保险费／率
     */
    @Column(name = "insur_rate")
    private BigDecimal insurRate;

    /**
     * 杂费币制
     */
    @Column(name = "other_curr", length = 6)
    private String otherCurr;

    /**
     * 杂费标志
     */
    @Column(name = "other_mark", length = 10)
    private String otherMark;

    /**
     * 杂费／率
     */
    @Column(name = "other_rate")
    private BigDecimal otherRate;

    /**
     * 备注
     */
    @Column(name = "remark", length = 255)
    private String remark;

    /**
     * 其他包装
     */
    @Column(name = "other_wrap", length = 1000)
    private String otherWrap;

    /**
     * 申请证书
     */
    @Column(name = "request_cert", length = 2000)
    private String requestCert;

    /**
     * 是否报关
     */
    @Column(name = "dclcus_flag", length = 10)
    private String dclcusFlag;

    /**
     * 是否报关类型
     */
    @Column(name = "dclcus_typecd", length = 10)
    private String dclcusTypecd;

    /**
     * 卸毕日期
     */
    @Column(name = "cmpl_dschrg_dt", length = 50)
    private String cmplDschrgDt;

    /**
     * 原集装箱标识
     */
    @Column(name = "orig_box_flag", length = 50)
    private String origBoxFlag;

    /**
     * B/L 号
     */
    @Column(name = "bl_no", length = 50)
    private String blNo;

    /**
     * 原产地证明
     */
    @Column(name = "license_docus_y", length = 255)
    private String licenseDocusY;

    /**
     * 优惠贸易协定项下原产地
     */
    @Column(name = "rcep_orig_place_code", length = 255)
    private String rcepOrigPlaceCode;

    /**
     * 核注清单编号
     */
    @Column(name = "inv_no", length = 200)
    private String invNo;

    /**
     * 报关单编号
     */
    @Column(name = "dec_no", length = 200)
    private String decNo;

    /**
     * 报关单表体项
     */
    @OneToMany(mappedBy = "cusDeclareHead", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CusDeclareGood> cusDeclareGoods = new ArrayList<>();

    /**
     * 报关单集装箱
     */
    @OneToMany(mappedBy = "cusDeclareHead", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CusDeclareContainer> cusDeclareContainers = new ArrayList<>();

    /**
     * 报关单随附单证
     */
    @OneToMany(mappedBy = "cusDeclareHead", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CusDeclareLicenseDocus> cusDeclareLicenseDocus = new ArrayList<>();

    /**
     * 报关单企业资质
     */
    @OneToMany(mappedBy = "cusDeclareHead", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CusDeclareCopLimit> cusDeclareCopLimits = new ArrayList<>();

    /**
     * 报关单商品许可证
     */
    @OneToMany(mappedBy = "cusDeclareHead", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CusDeclareGoodLimit> cusDeclareGoodLimits = new ArrayList<>();

    /**
     * 报关单使用单位
     */
    @OneToMany(mappedBy = "cusDeclareHead", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CusDeclareUser> cusDeclareUsers = new ArrayList<>();
}
