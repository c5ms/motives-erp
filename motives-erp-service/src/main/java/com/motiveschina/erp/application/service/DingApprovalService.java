package com.motiveschina.erp.application.service;

import cn.hutool.json.JSONUtil;
import com.dingtalk.api.request.OapiProcessinstanceCreateRequest;
import com.motiveschina.erp.domain.approval.DingApprovalOperationResult;
import com.motiveschina.erp.application.model.command.DingApprovalSaveCommand;
import com.motiveschina.erp.application.model.query.DingApprovalQuery;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalConstant;
import com.motiveschina.erp.domain.approval.DingApprovalField;
import com.motiveschina.erp.domain.approval.DingApprovalFilter;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.domain.approval.DingApprovalBizAction;
import com.motiveschina.erp.domain.approval.DingApprovalResult;
import com.motiveschina.erp.domain.approval.DingApprovalTask;
import com.motiveschina.erp.domain.approval.DingApprovalOperation;
import com.motiveschina.erp.domain.approval.DingApprovalOperationType;
import com.dingtalk.api.response.OapiProcessinstanceGetResponse;
import com.motiveschina.erp.application.model.dto.DingApprovalDetailDto;
import com.motiveschina.erp.application.model.command.DingApprovalCommentCommand;
import com.motiveschina.erp.application.model.command.DingApprovalExecuteCommand;
import com.motiveschina.erp.application.model.command.DingApprovalForwardCommand;
import com.motiveschina.erp.application.model.command.DingApprovalRevokeCommand;
import com.motiveschina.erp.domain.approval.DingApprovalRepository;
import com.motiveschina.erp.domain.common.user.DingDeptRepository;
import com.motiveschina.erp.domain.common.user.DingUserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Deprecated
public class DingApprovalService {

    private final DingApprovalRepository dingApprovalRepository;
    private final DingUserRepository dingUserRepository;
    private final DingDeptRepository dingDeptRepository;
    private final DingClient dingClient;

    @Transactional(readOnly = true)
    public Page<DingApproval> query(DingApprovalQuery query, Pageable pageable) {
        var filter = DingApprovalFilter.builder()
            .processInstanceId(query.getProcessInstanceId())
            .title(query.getTitle())
            .status(query.getStatus())
            .originatorUserId(query.getOriginatorUserId())
            .build();
        return dingApprovalRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public DingApproval save(DingApprovalSaveCommand command) {

        var dingApproval = new DingApproval();
        dingApproval.setProcessCode("PROC-C9173A9D-1C21-4EE3-9049-EA21DC62E8DC");
        dingApproval.setProcessName(StringUtils.isNotBlank(command.getFormTypeName()) ? command.getFormTypeName() : command.getFormType());
        dingApproval.setTitle(command.getFormTypeName());
        dingApproval.setStatus(DingApprovalStatus.RUNNING);
        List<DingApprovalField> fields = new ArrayList<>();
        if (StringUtils.isNotBlank(command.getTitle())) {
            DingApprovalField field = new DingApprovalField();
            field.setDingApproval(dingApproval);
            field.setFieldName("合同编号");
            field.setFieldValue(command.getTitle());
            field.setComponentType("TextField");
            fields.add(field);
        }
        if (StringUtils.isNotBlank(command.getMultiTitle())) {
            DingApprovalField field = new DingApprovalField();
            field.setDingApproval(dingApproval);
            field.setFieldName("多行标题");
            field.setFieldValue(command.getMultiTitle());
            field.setComponentType("TextareaField");
            fields.add(field);
        }
        if (command.getDays() != null) {
            DingApprovalField field = new DingApprovalField();
            field.setDingApproval(dingApproval);
            field.setFieldName("天数");
            field.setFieldValue(String.valueOf(command.getDays()));
            field.setComponentType("NumberField");
            fields.add(field);
        }
        if (StringUtils.isNotBlank(command.getDate())) {
            DingApprovalField field = new DingApprovalField();
            field.setDingApproval(dingApproval);
            field.setFieldName("日期");
            field.setFieldValue(command.getDate());
            field.setComponentType("DateField");
            fields.add(field);
        }
        if (command.getAmount() != null) {
            DingApprovalField field = new DingApprovalField();
            field.setDingApproval(dingApproval);
            field.setFieldName("金额");
            field.setFieldValue(command.getAmount().toString());
            field.setComponentType("MoneyField");
            fields.add(field);
        }
        if (StringUtils.isNotBlank(command.getSingleSelect())) {
            DingApprovalField field = new DingApprovalField();
            field.setDingApproval(dingApproval);
            field.setFieldName("单选框");
            field.setFieldValue(command.getSingleSelect());
            field.setComponentType("SelectField");
            fields.add(field);
        }
        if (CollectionUtils.isNotEmpty(command.getMultiSelect())) {
            DingApprovalField field = new DingApprovalField();
            field.setDingApproval(dingApproval);
            field.setFieldName("多选框");
            field.setFieldValue(JSONUtil.toJsonStr(command.getMultiSelect()));
            field.setComponentType("MultiSelectField");
            fields.add(field);
        }
        dingApproval.setFields(fields);

        dingApprovalRepository.save(dingApproval);

        Map<String, String> fieldMap = new HashMap<>();
        for (DingApprovalField field : fields) {
            fieldMap.put(field.getFieldName(), field.getFieldValue());
        }
        List<OapiProcessinstanceCreateRequest.FormComponentValueVo> formComponentValues = convertToFormComponentValues(fieldMap);
        String processInstanceId = dingClient.startProcessInstance(
            "PROC-C9173A9D-1C21-4EE3-9049-EA21DC62E8DC",
            "17612670030328591",
            933267181L,
            formComponentValues);

        dingApproval.setProcessInstanceId(processInstanceId);
        dingApprovalRepository.save(dingApproval);
        //更新
        this.refreshFromProcessInstance(dingApproval);
        return dingApproval;
    }

    private List<OapiProcessinstanceCreateRequest.FormComponentValueVo> convertToFormComponentValues(Map<String, String> fieldMap) {
        List<OapiProcessinstanceCreateRequest.FormComponentValueVo> formComponentValues = new ArrayList<>();

        for (Map.Entry<String, String> entry : fieldMap.entrySet()) {
            String fieldName = entry.getKey();
            String fieldValue = entry.getValue();

            var component = new OapiProcessinstanceCreateRequest.FormComponentValueVo();
            component.setName(fieldName);
            component.setValue(fieldValue);

            formComponentValues.add(component);
        }

        return formComponentValues;
    }

    @Transactional(readOnly = true)
    public DingApprovalDetailDto getDetail(String processInstanceId) {
        DingApproval approval = dingApprovalRepository.findByProcessInstanceId(processInstanceId);
        if (approval == null) {
            return null;
        }

        Map<String, String> formComponentValues = new LinkedHashMap<>();
        if (approval.getFields() != null) {
            for (DingApprovalField field : approval.getFields()) {
                if (StringUtils.isNotBlank(field.getFieldName())) {
                    formComponentValues.put(field.getFieldName(), field.getFieldValue() != null ? field.getFieldValue() : "");
                }
            }
        }

        List<DingApprovalDetailDto.TaskDto> tasks = new ArrayList<>();
        if (approval.getTasks() != null) {
            for (DingApprovalTask task : approval.getTasks()) {
                DingApprovalDetailDto.TaskDto dto = DingApprovalDetailDto.TaskDto.builder()
                    .taskId(task.getTaskId())
                    .taskStatus(task.getTaskStatus())
                    .taskResult(task.getTaskResult())
                    .userId(task.getUserId())
                    .build();
                if (task.getCreateAt() != null) {
                    dto.setCreateTime(java.sql.Timestamp.valueOf(task.getCreateAt()).getTime());
                }
                if (task.getFinishTime() != null) {
                    dto.setFinishTime(java.sql.Timestamp.valueOf(task.getFinishTime()).getTime());
                }
                if (StringUtils.isNotBlank(task.getUserId())) {
                    dingUserRepository.findByUserId(task.getUserId())
                        .ifPresent(dingUser -> {
                            dto.setUserName(dingUser.getName());
                            dto.setAlias(dingUser.getAlias());
                            dto.setAvatar(dingUser.getAvatar());
                            if (dingUser.getDeptId() > 0) {
                                dingDeptRepository.findByDeptId(dingUser.getDeptId())
                                    .ifPresent(dingDept -> dto.setDeptName(dingDept.getName()));
                            }
                        });
                }
                tasks.add(dto);
            }
        }

        tasks = tasks.stream()
            .sorted(Comparator.comparing((DingApprovalDetailDto.TaskDto t) -> t.getCreateTime() != null ? t.getCreateTime() : 0L))
            .collect(Collectors.toList());

        List<DingApprovalDetailDto.OperationRecordDto> operationRecords = new ArrayList<>();
        if (approval.getOperations() != null) {
            for (DingApprovalOperation record : approval.getOperations()) {
                DingApprovalDetailDto.OperationRecordDto dto = DingApprovalDetailDto.OperationRecordDto.builder()
                    .operationType(record.getType() != null ? record.getType().name() : null)
                    .userId(record.getUserId())
                    .result(record.getResult() != null ? record.getResult().name() : null)
                    .remark(record.getRemark())
                    .build();
                if (record.getOperationDate() != null) {
                    dto.setDate(Timestamp.valueOf(record.getOperationDate()).getTime());
                }
                if (StringUtils.isNotBlank(record.getUserId())) {
                    dingUserRepository.findByUserId(record.getUserId())
                        .ifPresent(dingUser -> {
                            dto.setUserName(dingUser.getName());
                            dto.setAlias(dingUser.getAlias());
                            dto.setAvatar(dingUser.getAvatar());
                            if (dingUser.getDeptId() > 0) {
                                dingDeptRepository.findByDeptId(dingUser.getDeptId())
                                    .ifPresent(dingDept -> dto.setDeptName(dingDept.getName()));
                            }
                        });
                }
                operationRecords.add(dto);
            }
        }

        operationRecords = operationRecords.stream()
            .sorted(Comparator.comparing((DingApprovalDetailDto.OperationRecordDto r) -> r.getDate() != null ? r.getDate() : 0L))
            .collect(Collectors.toList());

        List<DingApprovalDetailDto.CcUserDto> ccUsers = new ArrayList<>();
        if (approval.getCcUserIds() != null) {
            for (String userId : approval.getCcUserIds()) {
                if (StringUtils.isNotBlank(userId)) {
                    dingUserRepository.findByUserId(userId)
                        .ifPresent(dingUser -> {
                            DingApprovalDetailDto.CcUserDto ccUser = DingApprovalDetailDto.CcUserDto.builder()
                                .userId(userId)
                                .userName(dingUser.getName())
                                .avatar(dingUser.getAvatar())
                                .build();
                            ccUsers.add(ccUser);
                        });
                }
            }
        }

        DingApprovalDetailDto.DingApprovalDetailDtoBuilder builder = DingApprovalDetailDto.builder()
            .processInstanceId(processInstanceId)
            .title(approval.getTitle())
            .status(approval.getStatus() != null ? approval.getStatus().name() : null)
            .formComponentValues(formComponentValues)
            .operationRecords(operationRecords)
            .tasks(tasks)
            .ccUsers(ccUsers);

        if (approval.getCreateAt() != null) {
            builder.createTime(java.sql.Timestamp.valueOf(approval.getCreateAt()).getTime());
        }
        if (approval.getFinishTime() != null) {
            builder.finishTime(java.sql.Timestamp.valueOf(approval.getFinishTime()).getTime());
        }
        if (approval.getOriginatorUserId() != null) {
            builder.originatorUserId(approval.getOriginatorUserId());
            dingUserRepository.findByUserId(approval.getOriginatorUserId())
                .ifPresent(dingUser -> builder.originatorUserName(dingUser.getName()));
        }
        if (approval.getOriginatorDeptName() != null) {
            builder.originatorDeptName(approval.getOriginatorDeptName());
        }
        if (StringUtils.isNotBlank(approval.getBusinessId())) {
            builder.businessId(approval.getBusinessId());
        }

        return builder.build();
    }

    private Long getRunningTaskId(String processInstanceId) {
        OapiProcessinstanceGetResponse.ProcessInstanceTopVo processInstance = dingClient.getProcessInstance(processInstanceId);
        if (processInstance.getTasks() != null) {
            for (OapiProcessinstanceGetResponse.TaskTopVo task : processInstance.getTasks()) {
                if (task != null && "RUNNING".equals(task.getTaskStatus())) {
                    try {
                        java.lang.reflect.Method getTaskIdMethod = task.getClass().getMethod("getTaskId");
                        Object taskIdObj = getTaskIdMethod.invoke(task);
                        if (taskIdObj != null) {
                            if (taskIdObj instanceof Long) {
                                return (Long) taskIdObj;
                            } else if (taskIdObj instanceof Number) {
                                return ((Number) taskIdObj).longValue();
                            } else {
                                return Long.parseLong(taskIdObj.toString());
                            }
                        }
                    } catch (Exception e) {
                        try {
                            java.lang.reflect.Method getTaskidMethod = task.getClass().getMethod("getTaskid");
                            Object taskIdObj = getTaskidMethod.invoke(task);
                            if (taskIdObj != null) {
                                if (taskIdObj instanceof Long) {
                                    return (Long) taskIdObj;
                                } else if (taskIdObj instanceof Number) {
                                    return ((Number) taskIdObj).longValue();
                                } else {
                                    return Long.parseLong(taskIdObj.toString());
                                }
                            }
                        } catch (Exception ex) {
                            log.error("获取taskId失败", ex);
                        }
                    }
                }
            }
        }
        throw new IllegalStateException("未找到运行中的审批任务");
    }

    @Transactional(rollbackFor = Exception.class)
    public void comment(DingApprovalCommentCommand command) {
        dingClient.addComment(command.getProcessInstanceId(), null, command.getText());
    }

    @Transactional(rollbackFor = Exception.class)
    public void execute(DingApprovalExecuteCommand command) {
        Long taskId = getRunningTaskId(command.getProcessInstanceId());
        dingClient.executeTask(command.getProcessInstanceId(), taskId, command.getResult().name(), null, command.getRemark());
    }

    @Transactional(rollbackFor = Exception.class)
    public void forward(DingApprovalForwardCommand command) {
        Long taskId = getRunningTaskId(command.getProcessInstanceId());
        dingClient.forwardWorkflowTask(command.getProcessInstanceId(), taskId, command.getToUserId(), null, command.getRemark());
    }

    @Transactional(rollbackFor = Exception.class)
    public void revoke(DingApprovalRevokeCommand command) {
        dingClient.revokeProcessInstance(command.getProcessInstanceId(), null, command.getRemark());
    }

    @Transactional(rollbackFor = Exception.class)
    public void refreshFromProcessInstance(DingApproval approval) {
        OapiProcessinstanceGetResponse.ProcessInstanceTopVo processInstance = dingClient.getProcessInstance(approval.getProcessInstanceId());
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
            log.error("未知的审批状态processInstance.getResult(): {}", processInstance.getResult());
        }
        if (processInstance.getFinishTime() != null) {
            approval.setFinishTime(new Timestamp(processInstance.getFinishTime().getTime()).toLocalDateTime());
        }
        try {
            approval.setBizAction(DingApprovalBizAction.valueOf(processInstance.getBizAction()));
        } catch (IllegalArgumentException e) {
            log.error("未知的业务动作processInstance.getBizAction(): {}", processInstance.getBizAction());
        }
        try {
            approval.setResult(DingApprovalResult.valueOf(processInstance.getResult()));
        } catch (IllegalArgumentException e) {
            log.error("未知的审批结果processInstance.getResult(): {}", processInstance.getResult());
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
       List<DingApprovalOperation> operationRecords = new ArrayList<>();
        if(processInstance.getOperationRecords()!=null){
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
                    operationRecord.setOperationDate(new java.sql.Timestamp(record.getDate().getTime()).toLocalDateTime());
                }
             operationRecords.add(operationRecord);
        }
    }
        approval.setOperations(operationRecords);
        approval.setCreateAt(new Timestamp(processInstance.getCreateTime().getTime()).toLocalDateTime());
        handleApprovalResult(approval);
        dingApprovalRepository.save(approval);
  }

    private void handleApprovalResult(DingApproval approval) {
        if (DingApprovalStatus.COMPLETED == approval.getStatus() || DingApprovalStatus.TERMINATED == approval.getStatus()) {
            String approvalName = approval.getBasicInfo() != null ? approval.getBasicInfo().getName() : null;
            if (StringUtils.isNotBlank(approvalName)) {
                if (DingApprovalConstant.PURCHASE_CONTRACT.equals(approvalName)) {
                    handlePurchaseContractApprovalResult(approval);
                } else if (DingApprovalConstant.PRODUCTION_CONTRACT.equals(approvalName)) {
                    handleProductionContractApprovalResult(approval);
                }
            }
        }
    }

    private void handlePurchaseContractApprovalResult(DingApproval approval) {
    }

    private void handleProductionContractApprovalResult(DingApproval approval) {
    }
}

