package com.motiveschina.erp.domain.shipment.singlewindow;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 核注清单表体项
 */
@Entity
@Table(name = "sas_invt_list")
@Getter
@Setter
@FieldNameConstants
public class SasInvtList extends AbstractDomainRoot {

    @ManyToOne
    @JoinColumn(name = "invt_head_type_id")
    private SasInvtHead sasInvtHead;

    /**
     * 中心统一编号
     */
    @Column(name = "seq_no")
    private String seqNo;

    /**
     * 商品序号
     */
    @Column(name = "gds_seq_no")
    private Integer gdsSeqNo;

    /**
     * 备案序号(对应底账序号
     */
    @Column(name = "putrec_seq_no")
    private Integer putrecSeqNo;

    /**
     * 商品料号
     */
    @Column(name = "gds_mtno")
    private String gdsMtno;

    /**
     * 商品编码
     */
    @Column(name = "gde_cd")
    private String gdeCd;

    /**
     * 商品名称
     */
    @Column(name = "gds_nm")
    private String gdsNm;

    /**
     * 商品规格型号
     */
    @Column(name = "gds_spcf_model_desc")
    private String gdsSpcfModelDesc;

    /**
     * 申报计量单位
     */
    @Column(name = "dcl_unit")
    private String dclUnit;

    /**
     * 法定计量单位
     */
    @Column(name = "lawf_unit")
    private String lawfUnit;

    /**
     * 法定第二计量
     */
    @Column(name = "secd_lawf_unit")
    private String secdLawfUnit;

    /**
     * 原产国(地区）
     */
    @Column(name = "nat")
    private String nat;

    /**
     * 企业申报单价
     */
    @Column(name = "dcl_uprc_amt", precision = 19, scale = 4)
    private BigDecimal dclUprcAmt;

    /**
     * 企业申报总价
     */
    @Column(name = "dcl_total_amt", precision = 19, scale = 2)
    private BigDecimal dclTotalAmt;

    /**
     * 美元统计总金额
     */
    @Column(name = "usd_stat_total_amt", precision = 25, scale = 5)
    private BigDecimal usdStatTotalAmt;

    /**
     * 币制
     */
    @Column(name = "dcl_curr")
    private String dclCurr;

    /**
     * 法定数量
     */
    @Column(name = "lawf_qty", precision = 19, scale = 5)
    private BigDecimal lawfQty;

    /**
     * 第二法定数量
     */
    @Column(name = "secd_lawf_qty", precision = 19, scale = 5)
    private BigDecimal secdLawfQty;

    /**
     * 重量比例因子
     */
    @Column(name = "wt_sf_val", precision = 19, scale = 5)
    private BigDecimal wtSfVal;

    /**
     * 第一比例因子
     */
    @Column(name = "fst_sf_val", precision = 19, scale = 5)
    private BigDecimal fstSfVal;

    /**
     * 第二比例因子
     */
    @Column(name = "secd_sf_val", precision = 19, scale = 5)
    private BigDecimal secdSfVal;

    /**
     * 申报数量
     */
    @Column(name = "dcl_qty", precision = 19, scale = 5)
    private BigDecimal dclQty;

    /**
     * 毛重
     */
    @Column(name = "gross_wt", precision = 19, scale = 5)
    private BigDecimal grossWt;

    /**
     * 净重
     */
    @Column(name = "net_wt", precision = 19, scale = 5)
    private BigDecimal netWt;

    /**
     * 征免方式
     */
    @Column(name = "lvrylf_mode")
    private String lvrylfMode;

    /**
     * 单耗版本号
     */
    @Column(name = "ucns_verno")
    private String ucnsVerno;

    /**
     * 报关单商品序号
     */
    @Column(name = "entry_gds_seq_no")
    private Integer entryGdsSeqNo;

    /**
     * 归类标志
     */
    @Column(name = "cly_mark")
    private String clyMark;

    /**
     * 流转申报表序号
     */
    @Column(name = "apply_tb_seq_no")
    private Integer applyTbSeqNo;

    /**
     * 最终目的国(地区
     */
    @Column(name = "destination_nat")
    private String destinationNat;

    /**
     * 修改标志
     */
    @Column(name = "modf_mark")
    private String modfMark;

    /**
     * 备注
     */
    @Column(name = "rmk")
    private String rmk;

    /**
     * 来源标识
     */
    @Column(name = "param1")
    private String param1;
}

