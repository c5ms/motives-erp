package com.motiveschina.erp.domain.approval;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "ding_approval_operation")
@Getter
@Setter
public class DingApprovalOperation extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ding_approval_id", nullable = false)
    private DingApproval dingApproval;

    /**
     * 操作人
     */
    @Column(name = "user_id")
    private String userId;

    /**
     * 操作时间
     */
    @Column(name = "operation_date")
    private LocalDateTime operationDate;

    /**
     * 操作类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private DingApprovalOperationType type;

    /**
     * 操作结果
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "result")
    private DingApprovalOperationResult result;

    /**
     * 操作结果描述
     */
    @Column(name = "remark", length = 1000)
    private String remark;
}

