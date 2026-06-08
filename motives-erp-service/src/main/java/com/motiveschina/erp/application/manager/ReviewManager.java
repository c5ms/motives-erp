package com.motiveschina.erp.application.manager;

import com.dingtalk.api.response.OapiProcessinstanceGetResponse.FormComponentValueVo;
import com.dingtalk.api.response.OapiProcessinstanceGetResponse.OperationRecordsVo;
import com.dingtalk.api.response.OapiProcessinstanceGetResponse.ProcessInstanceTopVo;
import com.dingtalk.api.response.OapiProcessinstanceGetResponse.TaskTopVo;
import com.google.common.collect.Lists;
import com.motiveschina.erp.application.common.DingProperties;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.approval.*;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 审批管理器
 * 职责：钉钉审批数据同步与审批流程触发
 */
@Component
@RequiredArgsConstructor
public class ReviewManager {

    private final DingClient dingClient;
    private final DingApprovalRepository dingApprovalRepository;
    private final List<ReviewHandler<?>> handlers;
    private final DingProperties dingProperties;

    /**
     * 发起审批流程（预留功能）
     * <p>
     * 流程：
     * 1. 获取当前操作用户
     * 2. 筛选支持该业务类型的Handler
     * 3. 若Handler返回审批实例，则立即同步数据
     * <p>
     * 设计说明：一个业务对象可触发多个审批流程
     */
    @SuppressWarnings("unchecked")
    public void startReview(AbstractDomainRoot entity) {
        var handler = getHandler(entity).orElseThrow(() -> BusinessException.of("触发审批失败"));

        if(dingProperties.isAutoApprovePass()){
            handler.start(entity);
            handler.agree(entity);
            return;
        }

        var approval = handler.toDingApproval(entity);
        var formValues = handler.toDingForm(entity);

        var processInstanceId = dingClient.startProcessInstance(approval.getProcessCode(), approval.getOriginatorUserId(), approval.getOriginatorDeptId(), formValues);
        approval.setProcessInstanceId(processInstanceId);

        this.refreshReview(approval);
        dingApprovalRepository.save(approval);

        handler.start(entity);
    }

    /**
     * 撤回审批流程
     * <p>
     * 流程：
     * 1. 查找审批实例
     * 2. 调用钉钉撤回 API
     * 3. 同步审批状态
     * 4. 调用 Handler 处理业务逻辑
     */

    public void revokeReview(AbstractDomainRoot entity) {
        var handler = getHandler(entity).orElseThrow(() -> BusinessException.of("撤销审批失败"));
        if(dingProperties.isAutoApprovePass()){
            handler.terminate(entity);
            return;
        }

        var approval = dingApprovalRepository.findByBasicInfoId(entity.getId()).orElseThrow(() -> BusinessException.of("审批实例不存在"));

        dingClient.revokeProcessInstance(approval.getProcessInstanceId(), ServiceUtils.getDingUser().getDingUserId(), "发起人撤回");

        approval.setStatus(DingApprovalStatus.TERMINATED);
        dingApprovalRepository.save(approval);

        handler.terminate(entity);
    }


    /**
     * 从钉钉API同步审批数据
     * <p>
     * 流程：
     * 1. 获取钉钉审批实例最新状态
     * 2. 同步数据到本地实体
     * 3. 持久化审批数据
     * 4. 测试环境模拟审批通过（配置项）
     * 5. 通知Handler处理审批结果回调
     */
    public void refreshReview(DingApproval approval) {
        ProcessInstanceTopVo vo = dingClient.getProcessInstance(approval.getProcessInstanceId());
        applyProcessInstanceToApproval(approval, vo);
        dingApprovalRepository.save(approval);

        if (dingProperties.isAutoApprovePass()) {
            approval.setStatus(DingApprovalStatus.COMPLETED);
            approval.setResult(DingApprovalResult.agree);
        }

        var handler = getHandler(approval).orElseThrow(() -> BusinessException.of("处理审批结果失败，无法获取审批处理器"));

        var domain = handler.retrieveDomain(approval);
        var status = approval.getStatus();
        var result = approval.getResult();

        if (status == DingApprovalStatus.COMPLETED && result == DingApprovalResult.agree) {
            handler.agree(domain);

        }
        if (status == DingApprovalStatus.COMPLETED && result == DingApprovalResult.refuse) {
            handler.refuse(domain);
        }
        if (status == DingApprovalStatus.TERMINATED) {
            handler.terminate(domain);
        }
    }

    @SuppressWarnings("unchecked")
    private Optional<ReviewHandler<AbstractDomainRoot>> getHandler(DingApproval approval) {
        return handlers.stream()
            .filter(h -> h.supports(approval))
            .findFirst()
            .map(handler -> (ReviewHandler<AbstractDomainRoot>) handler);
    }

    @SuppressWarnings("unchecked")
    private Optional<ReviewHandler<AbstractDomainRoot>> getHandler(AbstractDomainRoot entity) {
        return handlers.stream()
            .filter(handler -> handler.supports(entity))
            .findFirst()
            .map(handler -> (ReviewHandler<AbstractDomainRoot>) handler);
    }


    private void applyProcessInstanceToApproval(DingApproval approval, ProcessInstanceTopVo vo) {
        applyBasicInfo(approval, vo);
        applyFieldsAndTasks(approval, vo);
        applyOperations(approval, vo);
        approval.setCreateAt(toLocalDateTime(vo.getCreateTime()));
    }

    private void applyBasicInfo(DingApproval approval, ProcessInstanceTopVo vo) {
        approval.setTitle(vo.getTitle());
        approval.setBusinessId(vo.getBusinessId());
        approval.setOriginatorUserId(vo.getOriginatorUserid());
        approval.setOriginatorDeptName(vo.getOriginatorDeptName());
        approval.setCcUserIds(vo.getCcUserids());
        if (vo.getFinishTime() != null) {
            approval.setFinishTime(toLocalDateTime(vo.getFinishTime()));
        }
        approval.setStatus(parseEnum(DingApprovalStatus.class, vo.getStatus()));
        approval.setResult(parseEnum(DingApprovalResult.class, vo.getResult()));
        approval.setBizAction(parseEnum(DingApprovalBizAction.class, vo.getBizAction()));
    }

    private void applyFieldsAndTasks(DingApproval approval, ProcessInstanceTopVo vo) {
        syncFields(approval, vo);
        syncTasks(approval, vo);
        calculateExecutors(approval, vo);
    }

    /**
     * 同步表单字段数据
     * <p>
     * 场景：从钉钉API同步审批表单字段
     * <br>
     * 流程：遍历表单值 → 过滤无效值 → 创建字段对象
     * </p>
     */
    private void syncFields(DingApproval approval, ProcessInstanceTopVo vo) {
        List<DingApprovalField> fields = new ArrayList<>();
        if (vo.getFormComponentValues() != null) {
            for (FormComponentValueVo formValue : vo.getFormComponentValues()) {
                // 规则：过滤钉钉API返回的字符串"null"（非Java null）
                if (formValue != null && !"null".equals(formValue.getValue())) {
                    DingApprovalField field = approval.createField();
                    field.setFieldId(formValue.getId());
                    field.setFieldName(formValue.getName());
                    field.setFieldValue(formValue.getValue());
                    field.setComponentType(formValue.getComponentType());
                    fields.add(field);
                }
            }
        }
        approval.setFields(fields);
    }

    /**
     * 同步审批任务数据
     * <p>
     * 任务状态枚举：RUNNING/COMPLETED/CANCELED/PAUSED
     */
    private void syncTasks(DingApproval approval, ProcessInstanceTopVo vo) {
        List<DingApprovalTask> tasks = new ArrayList<>();
        if (vo.getTasks() != null) {
            for (TaskTopVo task : vo.getTasks()) {
                DingApprovalTask approvalTask = approval.createTask();
                approvalTask.setTaskId(task.getTaskid());
                approvalTask.setUserId(task.getUserid());
                approvalTask.setTaskStatus(parseEnum(DingApprovalTaskStatus.class, task.getTaskStatus()));
                approvalTask.setTaskResult(parseEnum(DingApprovalTaskResult.class, task.getTaskResult()));
                if (task.getFinishTime() != null) {
                    approvalTask.setFinishTime(toLocalDateTime(task.getFinishTime()));
                }
                tasks.add(approvalTask);
            }
        }
        approval.setTasks(tasks);
    }

    /**
     * 计算执行人列表
     * <p>
     * 场景：从钉钉API同步审批任务后，计算执行人列表
     * <br>
     * 流程：汇总发起人和所有审批用户 → 区分待审批和已完成用户
     * </p>
     */
    private void calculateExecutors(DingApproval approval, ProcessInstanceTopVo vo) {
        List<DingApprovalTask> tasks = approval.getTasks();

        // 规则：allExecutedUserIds = 发起人 + 所有已参与审批的用户（用于权限判断）
        List<String> allExecutedUserIds = Lists.newArrayList(vo.getOriginatorUserid());
        allExecutedUserIds.addAll(tasks.stream().map(DingApprovalTask::getUserId).distinct().toList());
        approval.setAllExecutedUserIds(allExecutedUserIds);

        // 规则：waitExecutorUserIds = RUNNING状态任务的待审批用户（用于待办列表）
        approval.setWaitExecutorUserIds(tasks.stream()
            .filter(task -> task.getTaskStatus() == DingApprovalTaskStatus.RUNNING)
            .map(DingApprovalTask::getUserId)
            .distinct().toList());

        // 规则：executedUserIds = 非RUNNING状态任务的已完成审批用户（用于进度展示）
        approval.setExecutedUserIds(tasks.stream()
            .filter(task -> task.getTaskStatus() != DingApprovalTaskStatus.RUNNING)
            .map(DingApprovalTask::getUserId)
            .distinct().toList());
    }

    /**
     * 同步操作记录
     */
    private void applyOperations(DingApproval approval, ProcessInstanceTopVo vo) {
        List<DingApprovalOperation> operationRecords = new ArrayList<>();
        if (vo.getOperationRecords() != null) {
            for (OperationRecordsVo record : vo.getOperationRecords()) {
                DingApprovalOperation operationRecord = approval.createOperationRecord();
                operationRecord.setUserId(record.getUserid());
                operationRecord.setRemark(record.getRemark());
                if (record.getDate() != null) {
                    operationRecord.setOperationDate(toLocalDateTime(record.getDate()));
                }
                operationRecord.setType(parseEnum(DingApprovalOperationType.class, record.getOperationType()));
                operationRecord.setResult(parseEnum(DingApprovalOperationResult.class, record.getOperationResult()));
                operationRecords.add(operationRecord);
            }
        }
        approval.setOperations(operationRecords);
    }

    /**
     * 枚举值转换
     * <p>
     * 场景：从钉钉API字符串转换为枚举值
     * <br>
     * 流程：检查空值 → 尝试转换 → 处理异常
     * </p>
     */
    private <T extends Enum<T>> T parseEnum(Class<T> enumClass, String value) {
        // 规则：空值或空字符串视为无值而非错误，返回null允许后续逻辑处理
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Enum.valueOf(enumClass, value);
        } catch (IllegalArgumentException e) {
            throw BusinessException.of("未知的枚举值: " + enumClass.getSimpleName() + "=" + value);
        }
    }

    private LocalDateTime toLocalDateTime(java.util.Date date) {
        return new Timestamp(date.getTime()).toLocalDateTime();
    }
}
