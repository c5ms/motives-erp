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
 * 报关单使用单位
 */
@Entity
@Table(name = "cus_declare_user")
@Getter
@Setter
@FieldNameConstants
public class CusDeclareUser extends AbstractDomainRoot {

    @ManyToOne
    @JoinColumn(name = "head_uuid")
    private CusDeclareHead cusDeclareHead;

    /** 序号 */
    @Column(name = "SEQ_NO")
    private Integer seqNo;

    /** 使用单位联系人 */
    @Column(name = "USE_ORG_PERSON_CODE", length = 20)
    private String useOrgPersonCode;

    /** 使用单位联系电话 */
    @Column(name = "USE_ORG_PERSON_TEL", length = 20)
    private String useOrgPersonTel;
}
