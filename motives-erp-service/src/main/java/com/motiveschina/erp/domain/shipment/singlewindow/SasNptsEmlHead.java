package com.motiveschina.erp.domain.shipment.singlewindow;

import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.FetchType.LAZY;

/**
 * 电子手册表头
 */
@Table(name = "sas_npts_eml_head")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SasNptsEmlHead extends AbstractDomainRoot {

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    /**
     * 预录入统一编号
     */
    @Column(name = "seq_no")
    private String seqNo;

    /**
     * 手册编号
     */
    @Column(name = "eml_no")
    private String emlNo;

    /**
     * 手册类型
     */
    @Column(name = "eml_type")
    private String emlType;

    /**
     * 企业预录入编号
     */
    @Column(name = "etps_preent_no")
    private String etpsPreentNo;

    /**
     * 申报类型
     */
    @Column(name = "dcl_type")
    private String dclType;

    /**
     * 主管关区
     */
    @Column(name = "master_cus")
    private String masterCus;

    /**
     * 经营企业社会信用代码
     */
    @Column(name = "bizop_etps_sccd")
    private String bizopEtpsSccd;

    /**
     * 经营企业编码
     */
    @Column(name = "bizop_etpsno")
    private String bizopEtpsno;

    /**
     * 经营企业名称
     */
    @Column(name = "bizop_etps_nm", length = 200)
    private String bizopEtpsNm;

    /**
     * 收发货企业社会信用代码
     */
    @Column(name = "rvsngd_etps_sccd")
    private String rvsngdEtpsSccd;

    /**
     * 收货企业编码
     */
    @Column(name = "rcvgd_etpsno")
    private String rcvgdEtpsno;

    /**
     * 收发货企业名称
     */
    @Column(name = "rcvgd_etps_nm", length = 200)
    private String rcvgdEtpsNm;

    /**
     * 收货企业地区
     */
    @Column(name = "rcvgd_etps_dt")
    private String rcvgdEtpsDt;

    /**
     * 申报企业类型
     */
    @Column(name = "dcl_etps_type")
    private String dclEtpsType;

    /**
     * 申报企业社会信用代码
     */
    @Column(name = "dcl_etps_sccd")
    private String dclEtpsSccd;

    /**
     * 申报企业编码
     */
    @Column(name = "dcl_etpsno")
    private String dclEtpsno;

    /**
     * 申报企业名称
     */
    @Column(name = "dcl_etps_nm", length = 200)
    private String dclEtpsNm;

    /**
     * 申报时间，示例：20190101
     */
    @Column(name = "dcl_time")
    private LocalDate dclTime;

    /**
     * 监管方式
     */
    @Column(name = "supv_mode")
    private String supvMode;

    /**
     * 业务批准证编号
     */
    @Column(name = "apcret_no")
    private String apcretNo;

    /**
     * 进口合同号
     */
    @Column(name = "imp_ctrt_no")
    private String impCtrtNo;

    /**
     * 出口合同号
     */
    @Column(name = "exp_ctrt_no")
    private String expCtrtNo;

    /**
     * 有效期
     */
    @Column(name = "valid_date")
    private LocalDate validDate;

    /**
     * 征免性质
     */
    @Column(name = "redu_natr")
    private String reduNatr;

    /**
     * 加工种类
     */
    @Column(name = "produce_type")
    private String produceType;

    /**
     * 进出口岸
     */
    @Column(name = "impexp_port")
    private String impexpPort;

    /**
     * 单耗申报环节
     */
    @Column(name = "ucns_dcl_seg")
    private String ucns_dcl_seg;

    /**
     * 手册用途
     */
    @Column(name = "stnder_bank")
    private String stnderBank;

    /**
     * 加工生产能力
     */
    @Column(name = "product_ratio")
    private BigDecimal productRatio;

    /**
     * 进口币制
     */
    @Column(name = "imp_curr")
    private String impCurr;

    /**
     * 出口币制
     */
    @Column(name = "exp_curr")
    private String expCurr;

    /**
     * 申报来源标志
     */
    @Column(name = "dcl_type_mark")
    private String dclTypeMark;

    /**
     * 暂停进出口标记
     */
    @Column(name = "pause_impexp_mark")
    private String pauseImpexpMark;

    /**
     * 录入单位名称
     */
    @Column(name = "input_etps_nm", length = 200)
    private String inputEtpsNm;

    /**
     * 录入单位统一社会信用代码
     */
    @Column(name = "input_etps_sccd")
    private String inputEtpsSccd;

    /**
     * 录入单位代码
     */
    @Column(name = "input_etps_typecd")
    private String inputEtpsTypecd;

    /**
     * 备注
     */
    @Column(name = "rmk", length = 4000)
    private String rmk;

    /**
     * 录入时间
     */
    @Column(name = "input_time")
    private LocalDate inputTime;

    /**
     * 联系人
     */
    @Column(name = "link_man")
    private String linkMan;

    /**
     * 联系人电话
     */
    @Column(name = "link_man_tel")
    private String linkManTel;

    /**
     * 重点标识
     */
    @Column(name = "col1")
    private String col1;

    /**
     * 电子手册料件表体
     */
    @OneToMany(mappedBy = "sasNptsEmlHead", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SasNptsEmlImg> sasNptsEmlImgs = new ArrayList<>();

    /**
     * 电子手册成品表体
     */
    @OneToMany(mappedBy = "sasNptsEmlHead", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SasNptsEmlExg> sasNptsEmlExgs = new ArrayList<>();

    /**
     * 电子手册单耗表体
     */
    @OneToMany(mappedBy = "sasNptsEmlHead", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SasNptsEmlConsume> sasNptsEmlConsumes = new ArrayList<>();

    /**
     * 核注清单表头
     */
    @OneToMany(mappedBy = "sasNptsEmlHead", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SasInvtHead> sasInvtHeads = new ArrayList<>();

    /**
     * 加贸手册历史列表
     */
    @OneToMany(mappedBy = "sasNptsEmlHead", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SasInvtHeadFileHistory> fileHistorys = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private SasNptsEmlHeadStatus status = SasNptsEmlHeadStatus.DRAFT;

    public void submit() {
        if (status == SasNptsEmlHeadStatus.DRAFT) this.status = SasNptsEmlHeadStatus.EFFECTIVE;
    }

}
