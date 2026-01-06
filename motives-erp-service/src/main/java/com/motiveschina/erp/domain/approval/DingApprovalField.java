package com.motiveschina.erp.domain.approval;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ding_approval_field")
@Getter
@Setter
public class DingApprovalField extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ding_approval_id", nullable = false)
    private DingApproval dingApproval;

    @Column(name = "field_id")
    private String fieldId;

    @Column(name = "field_name")
    private String fieldName;

    @Column(name = "field_value", columnDefinition = "text")
    private String fieldValue;

    @Column(name = "component_type")
    private String componentType;

}

