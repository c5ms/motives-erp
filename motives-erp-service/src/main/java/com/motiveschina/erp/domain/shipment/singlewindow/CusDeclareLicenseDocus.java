package com.motiveschina.erp.domain.shipment.singlewindow;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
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

    /**
     * 序号
     */
    @Column(name = "seq_no")
    private Integer seqNo;

    /**
     * 单证代码
     */
    @Column(name = "docu_code", length = 1)
    private String docuCode;

    /**
     * 单证编号
     */
    @Column(name = "cert_code", length = 32)
    private String certCode;
}
