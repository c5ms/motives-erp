package com.motiveschina.erp.domain.shipment.singlewindow;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * 电子手册单耗表体
 */
@Entity
@Table(name = "sas_npts_eml_consume")
@Getter
@Setter
@FieldNameConstants
public class SasNptsEmlConsume extends AbstractDomainRoot {

    @ManyToOne
    @JoinColumn(name = "sas_npts_eml_head_id")
    private SasNptsEmlHead sasNptsEmlHead;

    /**
     * 预录入统一编号
     */
    @Column(name = "seq_no")
    private String seqNo;

    /**
     * 成品序号
     */
    @Column(name = "endprd_seq_no")
    private Integer endprdSeqNo;

    /**
     * 成品料号
     */
    @Column(name = "endprd_gds_mtno")
    private String endprdGdsMtno;

    /**
     * 料件序号
     */
    @Column(name = "mtpck_seq_no")
    private Integer mtpckSeqNo;

    /**
     * 料件料号
     */
    @Column(name = "mtpck_gds_mtno")
    private String mtpckGdsMtno;

    /**
     * 单耗版本号
     */
    @Column(name = "ucns_verno")
    private String ucnsVerno;

    /**
     * 单耗数量（未启用）
     */
    @Column(name = "ucns_qty", precision = 19, scale = 9)
    private BigDecimal ucnsQty;

    /**
     * 净耗数量（净用量）
     */
    @Column(name = "net_useup_qty", precision = 19, scale = 9)
    private BigDecimal netUseupQty;

    /**
     * 有形损耗率
     */
    @Column(name = "tgbl_loss_rate", precision = 19, scale = 9)
    private BigDecimal tgblLossRate;

    /**
     * 无形损耗率
     */
    @Column(name = "intgb_loss_rate", precision = 19, scale = 9)
    private BigDecimal intgbLossRate;

    /**
     * 单耗申报状态
     */
    @Column(name = "ucns_dcl_stu")
    private String ucnsDclStu;

    /**
     * 修改标记
     */
    @Column(name = "modf_mark")
    private String modfMark;

    /**
     * 保税料件比例
     */
    @Column(name = "bond_mtpck_prpr", precision = 19, scale = 9)
    private BigDecimal bondMtpckPrpr;

    /**
     * 企业执行标记代码
     */
    @Column(name = "etps_exe_mark")
    private String etpsExeMark;

    /**
     * 备注
     */
    @Column(name = "rmk", length = 4000)
    private String rmk;

    /**
     * 序号
     */
    @Column(name = "gseq_no")
    private Integer gseqNo;

    /**
     * 成品商品编码
     */
    @Column(name = "endprd_gde_cd")
    private String endprdGdeCd;

    /**
     * 成品商品名称
     */
    @Column(name = "endprd_gds_nm")
    private String endprdGdsNm;

    /**
     * 料件商品编码
     */
    @Column(name = "mtpck_gde_cd")
    private String mtpckGdeCd;

    /**
     * 料件商品名称
     */
    @Column(name = "mtpck_gds_nm")
    private String mtpckGdsNm;

    // 料件单耗
    @Column(name = "mtpck_ucns_qty", precision = 19, scale = 9)
    private BigDecimal mtpckUcnsQty;

    public void setMtpckUcnsQty() {
        if (this.netUseupQty != null && this.sasNptsEmlHead != null) {
            if (!this.sasNptsEmlHead.getEmlNo().contains("C09")) {
                if (this.tgblLossRate != null && !Objects.equals(this.tgblLossRate, BigDecimal.ZERO)) {
                    this.mtpckUcnsQty = this.netUseupQty.divide((BigDecimal.ONE.subtract(this.tgblLossRate.divide(BigDecimal.valueOf(100)))), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                }
            } else {
                this.mtpckUcnsQty = this.netUseupQty;
            }
        }
    }

}

