package com.motiveschina.erp.domain.shipment.singlewindow;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 电子手册成品表体
 */
@Entity
@Table(name = "sas_npts_eml_exg")
@Getter
@Setter
@FieldNameConstants
public class SasNptsEmlExg extends AbstractDomainRoot {

    @ManyToOne
    @JoinColumn(name = "sas_npts_eml_head_id")
    private SasNptsEmlHead sasNptsEmlHead;

    /**
     * 预录入统一编号
     */
    @Column(name = "seq_no")
    private String seqNo;

    /**
     * 商品序号
     */
    @Column(name = "gds_seq_no")
    private Integer gdsSeqNo;

    /**
     * 料件成品标志
     */
    @Column(name = "mtpck_endprd_type")
    private String mtpckEndprdType;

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
     * 商品规格型号描述
     */
    @Column(name = "endprd_gds_spcf_model_desc")
    private String endprdGdsSpcfModelDesc;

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
     * 法定第二计量单位代码
     */
    @Column(name = "secd_lawf_unit")
    private String secdLawfUnit;

    /**
     * 申报数量
     */
    @Column(name = "dcl_qty", precision = 19, scale = 5)
    private BigDecimal dclQty;

    /**
     * 申报单价
     */
    @Column(name = "dcl_uprc_amt", precision = 19, scale = 5)
    private BigDecimal dclUprcAmt;

    /**
     * 申报总价
     */
    @Column(name = "dcl_total_amt", precision = 19, scale = 5)
    private BigDecimal dclTotalAmt;

    /**
     * 申报币制
     */
    @Column(name = "dcl_curr")
    private String dclCurr;

    /**
     * 原产国(地区)
     */
    @Column(name = "nat")
    private String nat;

    /**
     * 征免方式
     */
    @Column(name = "lvyrlf_mode")
    private String lvyrlfMode;

    /**
     * 商品属性
     */
    @Column(name = "gds_atr")
    private String gdsAtr;

    /**
     * 修改标志代码
     */
    @Column(name = "modf_mark")
    private String modfMark;

    /**
     * 备注
     */
    @Column(name = "rmk")
    private String rmk;

    // 已出口成品数量
    @Column(name = "exp_qty", precision = 19, scale = 5)
    private BigDecimal expQty = BigDecimal.ZERO;

    // 理论剩余出口成品数量
    @Column(name = "theor_remain_exp_qty", precision = 19, scale = 5)
    private BigDecimal theorRemainExpQty;
}
