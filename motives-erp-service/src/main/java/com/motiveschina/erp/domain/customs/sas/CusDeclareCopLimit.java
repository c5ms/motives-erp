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
 * 报关单企业资质
 */
@Entity
@Table(name = "cus_declare_cop_limit")
@Getter
@Setter
@FieldNameConstants
public class CusDeclareCopLimit extends AbstractDomainRoot {

    @ManyToOne
    @JoinColumn(name = "head_uuid")
    private CusDeclareHead cusDeclareHead;

    /** 序号 */
    @Column(name = "SEQ_NO")
    private Integer seqNo;

    /** 企业资质编号 */
    @Column(name = "ENT_QUALIF_NO", length = 100)
    private String entQualifNo;

    /** 企业资质类别代码 */
    @Column(name = "ENT_QUALIF_TYPE_CODE", length = 100)
    private String entQualifTypeCode;
}
