package com.motiveschina.erp.application.service.manager;

import com.dingtalk.api.response.OapiProcessinstanceGetResponse;
import com.google.common.collect.Lists;
import com.motiveschina.erp.application.config.DingProperties;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.approval.*;
import com.motiveschina.erp.domain.common.user.DingUser;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContract;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApprovalManager {

    private final DingClient dingClient;
    private final DingApprovalRepository dingApprovalRepository;
    private final List<ApprovalHandler> handlers;
    private final DingProperties dingProperties;


    @Transactional
    public void startReview(MaterialPurchaseContract contract) {
        DingUser user = (DingUser) ServiceUtils.getCurrentUser();
        handlers.forEach(approvalHandler -> approvalHandler.startReview(contract, user)
            .ifPresent(this::refreshReview));
    }

    @Transactional
    public void refreshReview(DingApproval approval) {
        OapiProcessinstanceGetResponse.ProcessInstanceTopVo processInstance = dingClient.getProcessInstance(approval.getProcessInstanceId());
        applyProcessInstanceToApproval(approval, processInstance);
        dingApprovalRepository.save(approval);
        //直接返回成功审批结果,测试环境跳过审批
        if (dingProperties.isSkip()) {
            approval.setStatus(DingApprovalStatus.COMPLETED);
            approval.setResult(DingApprovalResult.agree);
        }
        handlers.forEach(approvalHandler -> approvalHandler.approvalResult(approval));
    }

    private void applyProcessInstanceToApproval(DingApproval approval, OapiProcessinstanceGetResponse.ProcessInstanceTopVo processInstance) {
        approval.setTitle(processInstance.getTitle());
        approval.setBusinessId(processInstance.getBusinessId());
        approval.setOriginatorUserId(processInstance.getOriginatorUserid());
        approval.setOriginatorDeptName(processInstance.getOriginatorDeptName());
        try {
            approval.setStatus(DingApprovalStatus.valueOf(processInstance.getStatus()));
        } catch (IllegalArgumentException e) {
            log.error("未知的审批状态processInstance.getStatus(): {}", processInstance.getStatus());
        }
        try {
            approval.setResult(DingApprovalResult.valueOf(processInstance.getResult()));
        } catch (IllegalArgumentException e) {
            log.error("未知的审批结果processInstance.getResult(): {}", processInstance.getResult());
        }
        if (processInstance.getFinishTime() != null) {
            approval.setFinishTime(new Timestamp(processInstance.getFinishTime().getTime()).toLocalDateTime());
        }
        try {
            approval.setBizAction(DingApprovalBizAction.valueOf(processInstance.getBizAction()));
        } catch (IllegalArgumentException e) {
            log.error("未知的业务动作processInstance.getBizAction(): {}", processInstance.getBizAction());
        }
        approval.setCcUserIds(processInstance.getCcUserids());

        List<DingApprovalField> fields = new ArrayList<>();
        if (processInstance.getFormComponentValues() != null) {
            for (OapiProcessinstanceGetResponse.FormComponentValueVo formValue : processInstance.getFormComponentValues()) {
                if (formValue != null && !Objects.equals(formValue.getValue(), "null")) {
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
        List<DingApprovalTask> tasks = new ArrayList<>();
        if (processInstance.getTasks() != null) {
            for (OapiProcessinstanceGetResponse.TaskTopVo task : processInstance.getTasks()) {
                DingApprovalTask approvalTask = approval.createTask();
                approvalTask.setTaskId(task.getTaskid());
                approvalTask.setUserId(task.getUserid());
                approvalTask.setTaskStatus(task.getTaskStatus());
                approvalTask.setTaskResult(task.getTaskResult());
                if (task.getFinishTime() != null) {
                    approvalTask.setFinishTime(new Timestamp(task.getFinishTime().getTime()).toLocalDateTime());
                }
                tasks.add(approvalTask);
            }
        }
        approval.setTasks(tasks);

        //审批流程节点人保存
        List<String> executorUserIds = Lists.newArrayList();
        executorUserIds.add(processInstance.getOriginatorUserid());
        executorUserIds.addAll(tasks.stream().map(DingApprovalTask::getUserId).distinct().toList());
        approval.setAllExecutedUserIds(executorUserIds);

        approval.setWaitExecutorUserIds(tasks.stream()
            .filter(task -> "RUNNING".equals(task.getTaskStatus()))
            .map(DingApprovalTask::getUserId)
            .distinct().toList());

        approval.setExecutedUserIds(tasks.stream()
            .filter(task -> !"RUNNING".equals(task.getTaskStatus()))
            .map(DingApprovalTask::getUserId)
            .distinct().toList());

        List<DingApprovalOperation> operationRecords = new ArrayList<>();
        if (processInstance.getOperationRecords() != null) {
            for (OapiProcessinstanceGetResponse.OperationRecordsVo record : processInstance.getOperationRecords()) {
                DingApprovalOperation operationRecord = approval.createOperationRecord();
                operationRecord.setUserId(record.getUserid());
                try {
                    operationRecord.setType(DingApprovalOperationType.valueOf(record.getOperationType()));
                } catch (IllegalArgumentException e) {
                    log.error("未知的操作类型record.getOperationType(): {}", record.getOperationType());
                }
                try {
                    operationRecord.setResult(DingApprovalOperationResult.valueOf(record.getOperationResult()));
                } catch (IllegalArgumentException e) {
                    log.error("未知的操作类型record.getOperationResult(): {}", record.getOperationResult());
                }
                operationRecord.setRemark(record.getRemark());
                if (record.getDate() != null) {
                    operationRecord.setOperationDate(new Timestamp(record.getDate().getTime()).toLocalDateTime());
                }
                operationRecords.add(operationRecord);
            }
        }
        approval.setOperations(operationRecords);
        approval.setCreateAt(new Timestamp(processInstance.getCreateTime().getTime()).toLocalDateTime());
    }
}
