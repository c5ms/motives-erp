package com.motiveschina.erp.domain.shipment.singlewindow;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 核注清单表头
 */
@Table(name = "sas_invt_head")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SasInvtHead extends AbstractDomainRoot {

    /**
     * 清单编号
     */
    @Column(name = "bond_invt_no")
    private String bondInvtNo;

    /**
     * 清单预录入统一编号
     */
    @Column(name = "seq_no")
    private String seqNo;

    /**
     * 备案编号
     */
    @Column(name = "putrec_no")
    private String putrecNo;

    /**
     * 企业内部清单编号
     */
    @Column(name = "etps_inner_invt_no")
    private String etpsInnerInvtNo;

    /**
     * 经营企业社会信用代码
     */
    @Column(name = "bizop_etps_sccd")
    private String bizopEtpsSccd;

    /**
     * 经营企业编号
     */
    @Column(name = "bizop_etpsno")
    private String bizopEtpsno;

    /**
     * 经营企业名称
     */
    @Column(name = "bizop_etps_nm")
    private String bizopEtpsNm;

    /**
     * 收货企业编号
     */
    @Column(name = "rcvgd_etpsno")
    private String rcvgdEtpsno;

    /**
     * 收发货企业社会信用代码
     */
    @Column(name = "rvsngd_etps_sccd")
    private String rvsngdEtpsSccd;

    /**
     * 收货企业名称
     */
    @Column(name = "rcvgd_etps_nm")
    private String rcvgdEtpsNm;

    /**
     * 申报企业社会信用代码
     */
    @Column(name = "dcl_etps_sccd")
    private String dclEtpsSccd;

    /**
     * 申报企业编号
     */
    @Column(name = "dcl_etpsno")
    private String dclEtpsno;

    /**
     * 申报企业名称
     */
    @Column(name = "dcl_etps_nm")
    private String dclEtpsNm;

    /**
     * 清单申报时间
     */
    @Column(name = "invt_dcl_time")
    private String invtDclTime;

    /**
     * 报关单申报日期
     */
    @Column(name = "entry_dcl_time")
    private LocalDate entryDclTime;

    /**
     * 对应报关单编号
     */
    @Column(name = "entry_no")
    private String entryNo;

    /**
     * 关联清单编号
     */
    @Column(name = "rlt_invt_no")
    private String rltInvtNo;

    /**
     * 关联手（账册）备案编号
     */
    @Column(name = "rlt_putrec_no")
    private String rltPutrecNo;

    /**
     * 关联报关单编号
     */
    @Column(name = "rlt_entry_no")
    private String rltEntryNo;

    /**
     * 关联报关单境内收发货人社会信用代码
     */
    @Column(name = "rlt_entry_bizop_etps_sccd")
    private String rltEntryBizopEtpsSccd;

    /**
     * 关联报关单境内收发货人编号
     */
    @Column(name = "rlt_entry_bizop_etpsno")
    private String rltEntryBizopEtpsno;

    /**
     * 关联报关单境内收发货人名称
     */
    @Column(name = "rlt_entry_bizop_etps_nm")
    private String rltEntryBizopEtpsNm;

    /**
     * 关联报关单生产销售(消费)使用单位社会统一信用代码
     */
    @Column(name = "rlt_entry_rvsngd_etps_sccd")
    private String rltEntryRvsngdEtpsSccd;

    /**
     * 关联报关单生产销售(消费)使用单位编码
     */
    @Column(name = "rlt_entry_rcvgd_etpsno")
    private String rltEntryRcvgdEtpsno;

    /**
     * 关联报关单生产销售(消费)使用单位名称
     */
    @Column(name = "rlt_entry_rcvgd_etps_nm")
    private String rltEntryRcvgdEtpsNm;

    /**
     * 关联报关单申报单位社会统一信用代码
     */
    @Column(name = "rlt_entry_dcl_etps_sccd")
    private String rltEntryDclEtpsSccd;

    /**
     * 关联报关单海关申报单位编码
     */
    @Column(name = "rlt_entry_dcl_etpsno")
    private String rltEntryDclEtpsno;

    /**
     * 关联报关单申报单位名称
     */
    @Column(name = "rlt_entry_dcl_etps_nm")
    private String rltEntryDclEtpsNm;

    /**
     * 进出境关别
     */
    @Column(name = "impexp_port")
    private String impexpPort;

    /**
     * 申报地关区代码
     */
    @Column(name = "dcl_plc_cus")
    private String dclPlcCus;

    /**
     * 进出口标记代码
     */
    @Column(name = "impexp_mark")
    @Enumerated(EnumType.STRING)
    private SasInvtHeadImpexpType impexpMark = SasInvtHeadImpexpType.IMPORT;

    /**
     * 料件成品标记代码
     */
    @Column(name = "mtpck_endprd_mark")
    @Enumerated(EnumType.STRING)
    private SasInvtHeadListType mtpckEndprdMark = SasInvtHeadListType.BULK;

    /**
     * 监管方式代码
     */
    @Column(name = "supv_mode")
    private String supvMode;

    /**
     * 运输方式代码
     */
    @Column(name = "trsp_mode")
    private String trspMode;

    /**
     * 是否报关标志
     */
    @Column(name = "dclcus_flag")
    private String dclcusFlag;

    /**
     * 报关类型代码
     */
    @Column(name = "dclcus_type")
    private String dclcusType;

    /**
     * 核扣标记代码
     */
    @Column(name = "vrfded_mark")
    private String vrfdedMark;

    /**
     * 清单进出卡口状态代码
     */
    @Column(name = "invt_iochkpt_stu")
    private String invtIochkptStu;

    /**
     * 预核扣时间
     */
    @Column(name = "prevd_time")
    private LocalDate prevdTime;

    /**
     * 正式核扣时间
     */
    @Column(name = "formal_vrfded_time")
    private LocalDate formalVrfdedTime;

    /**
     * 申请表编号
     */
    @Column(name = "apply_no")
    private String applyNo;

    /**
     * 流转类型
     */
    @Column(name = "list_type")
    private String listType;

    /**
     * 录入企业编号
     */
    @Column(name = "input_code")
    private String inputCode;

    /**
     * 录入企业社会信用代码
     */
    @Column(name = "input_credit_code")
    private String inputCreditCode;

    /**
     * 录入单位名称
     */
    @Column(name = "input_name")
    private String inputName;

    /**
     * 申报人IC卡号
     */
    @Column(name = "ic_card_no")
    private String icCardNo;

    /**
     * 录入日期
     */
    @Column(name = "input_time")
    private String inputTime;

    /**
     * 清单状态
     */
    @Column(name = "list_stat")
    private String listStat;

    /**
     * 对应报关单申报单位社会统一信用代码
     */
    @Column(name = "corr_entry_dcl_etps_sccd")
    private String corrEntryDclEtpsSccd;

    /**
     * 对应报关单申报单位代码
     */
    @Column(name = "corr_entry_dcl_etps_no")
    private String corrEntryDclEtpsNo;

    /**
     * 对应报关单申报单位名称
     */
    @Column(name = "corr_entry_dcl_etps_nm")
    private String corrEntryDclEtpsNm;

    /**
     * 报关单类型
     */
    @Column(name = "dec_type")
    private String decType;

    /**
     * 变更次数
     */
    @Column(name = "chg_tms_cnt")
    private Long chgTmsCnt;

    /**
     * 起运/运抵国(地区)
     */
    @Column(name = "stship_trsarv_nat")
    private String stshipTrsarvNat;

    /**
     * 清单类型
     */
    @Column(name = "invt_type")
    private String invtType;

    /**
     * 报关状态
     */
    @Column(name = "entry_stu")
    private String entryStu;

    /**
     * 核放单生成标志代码
     */
    @Column(name = "passport_used_type")
    private String passportUsedType;

    /**
     * 申报类型
     */
    @Column(name = "dcl_type")
    private String dclType;

    /**
     * 报关单同步修改标志
     */
    @Column(name = "need_entry_modified")
    private String needEntryModified;

    /**
     * 计征金额
     */
    @Column(name = "levy_bl_amt")
    private String levyBlAmt;

    /**
     * 备注
     */
    @Column(name = "rmk")
    private String rmk;

    /**
     * 是否生成报关单
     */
    @Column(name = "gen_dec_flag")
    private String genDecFlag;

    /**
     * 清单用途
     */
    @Column(name = "param1")
    private String param1;

    /**
     * 核注清单表体
     */
    @OneToMany(mappedBy = "sasInvtHead", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SasInvtList> sasInvtLists = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "sas_npts_eml_head_id")
    private SasNptsEmlHead sasNptsEmlHead;
}
