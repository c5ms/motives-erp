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
    @JoinColumn(name = "ding_approval_id", nullable = false)
    private DingApproval dingApproval;

    /**
     * 任务ID
     */
    @Column(name = "task_id")
    private String taskId;

    /**
     * 处理人用户ID
     */
    @Column(name = "user_id")
    private String userId;

    /**
     * 任务状态
     */
    @Column(name = "task_status")
    private String taskStatus;

    /**
     * 任务结果
     */
    @Column(name = "task_result")
    private String taskResult;

    /**
     * 结束时间
     */
    @Column(name = "finish_time")
    private LocalDateTime finishTime;

}

