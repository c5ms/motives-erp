package com.motiveschina.erp.domain.approval;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "ding_approval_task")
@Getter
@Setter
public class DingApprovalTask extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ding_approval_id")
    private DingApproval dingApproval;

    @Column(name = "task_id")
    private String taskId;

    @Column(name = "user_id")
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "task_status")
    private DingApprovalTaskStatus taskStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "task_result")
    private DingApprovalTaskResult taskResult;

    @Column(name = "finish_time")
    private LocalDateTime finishTime;
}

