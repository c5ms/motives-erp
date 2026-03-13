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

/**
 * 报关单随附单证
 */
@Entity
@Table(name = "cus_declare_license_docus")
@Getter
@Setter
@FieldNameConstants
public class CusDeclareLicenseDocus extends AbstractDomainRoot {

    @ManyToOne
    @JoinColumn(name = "head_uuid")
    private CusDeclareHead cusDeclareHead;

    /** 序号 */
    @Column(name = "SEQ_NO")
    private Integer seqNo;

    /** 单证代码 */
    @Column(name = "DOCU_CODE", length = 1)
    private String docuCode;

    /** 单证编号 */
    @Column(name = "CERT_CODE", length = 32)
    private String certCode;
}
