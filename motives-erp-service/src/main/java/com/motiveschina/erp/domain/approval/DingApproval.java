package com.motiveschina.erp.domain.approval;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.approval.support.DingApprovalBasicInfoConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ding_approval")
@Getter
@Setter
@FieldNameConstants
public class DingApproval extends AbstractDomainRoot {

    /**
     * 实例Id
     */
    @Column(name = "process_instance_id")
    private String processInstanceId;

    /**
     * 业务领域基本信息
     */
    @Convert(converter = DingApprovalBasicInfoConverter.class)
    @Column(name = "basic_info", columnDefinition = "JSON")
    private DingApprovalBasicInfo basicInfo = new DingApprovalBasicInfo();

    /**
     * 钉钉审批号
     */
    @Column(name = "business_id")
    private String businessId;

    /**
     * 实例模板code
     */
    @Column(name = "process_code")
    private String processCode;


    /**
     * 审批标题
     */
    @Column(name = "title")
    private String title;

    /**
     * 发起人
     */
    @Column(name = "originator_user_id")
    private String originatorUserId;

    /**
     * 发起人部门名称
     */
    @Column(name = "originator_dept_name")
    private String originatorDeptName;

    /**
     * 全流程用户ID列表
     */
    @Column(name = "all_executed_user_ids", columnDefinition = "json")
    @Convert(converter = StringListConverter.class)
    private List<String> allExecutedUserIds = new ArrayList<>();

    /**
     * 已处理流程用户ID列表
     */
    @Column(name = "executed_user_ids", columnDefinition = "json")
    @Convert(converter = StringListConverter.class)
    private List<String> executedUserIds = new ArrayList<>();


    /**
     * 等待处理流程用户ID列表
     */
    @Column(name = "wait_executor_user_ids", columnDefinition = "json")
    @Convert(converter = StringListConverter.class)
    private List<String> waitExecutorUserIds = new ArrayList<>();

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private DingApprovalStatus status;

    /**
     * 审批结果
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "result")
    private DingApprovalResult result;

    /**
     * 业务动作
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "biz_action")
    private DingApprovalBizAction bizAction;

    /**
     * 完成时间
     */
    @Column(name = "finish_time")
    private LocalDateTime finishTime;

    /**
     * 抄送人用户ID列表
     */
    @Column(name = "cc_user_ids", columnDefinition = "json")
    @Convert(converter = StringListConverter.class)
    private List<String> ccUserIds = new ArrayList<>();

    /**
     * 表单字段列表
     */
    @OneToMany(mappedBy = "dingApproval", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DingApprovalField> fields = Lists.newArrayList();

    /**
     * 审批任务列表
     */
    @OneToMany(mappedBy = "dingApproval", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DingApprovalTask> tasks = Lists.newArrayList();

    /**
     * 操作记录列表
     */
    @OneToMany(mappedBy = "dingApproval", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DingApprovalOperation> operations = Lists.newArrayList();

    public DingApproval setFields(List<DingApprovalField> fields) {
        this.fields.clear();
        this.fields.addAll(fields);
        return this;
    }

    public void setTasks(List<DingApprovalTask> tasks) {
        this.tasks.clear();
        this.tasks.addAll(tasks);
    }

    public void setOperations(List<DingApprovalOperation> operations) {
        this.operations.clear();
        this.operations.addAll(operations);
    }

    public DingApprovalField createField() {
        DingApprovalField field = new DingApprovalField();
        field.setDingApproval(this);
        return field;
    }

    public DingApprovalTask createTask() {
        DingApprovalTask task = new DingApprovalTask();
        task.setDingApproval(this);
        return task;
    }

    public DingApprovalOperation createOperationRecord() {
        DingApprovalOperation record = new DingApprovalOperation();
        record.setDingApproval(this);
        return record;
    }
}
