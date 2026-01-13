package com.motiveschina.erp.application.service;

import cn.hutool.json.JSONUtil;
import com.dingtalk.api.request.OapiProcessinstanceCreateRequest;
import com.motiveschina.erp.application.service.manager.ApprovalManager;
import com.motiveschina.erp.domain.approval.DingApprovalOperationResult;
import com.motiveschina.erp.application.model.command.DingApprovalSaveCommand;
import com.motiveschina.erp.application.model.query.DingApprovalQuery;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.domain.approval.DingApproval;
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
    private final ApprovalManager approvalManager;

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
        DingApproval approval = dingApprovalRepository.findByProcessInstanceId(command.getProcessInstanceId());
        this.refreshFromProcessInstance(approval);
    }

    @Transactional(rollbackFor = Exception.class)
    public void execute(DingApprovalExecuteCommand command) {
        Long taskId = getRunningTaskId(command.getProcessInstanceId());
        dingClient.executeTask(command.getProcessInstanceId(), taskId, command.getResult().name(), null, command.getRemark());
        DingApproval approval = dingApprovalRepository.findByProcessInstanceId(command.getProcessInstanceId());
        this.refreshFromProcessInstance(approval);
    }

    @Transactional(rollbackFor = Exception.class)
    public void forward(DingApprovalForwardCommand command) {
        Long taskId = getRunningTaskId(command.getProcessInstanceId());
        dingClient.forwardWorkflowTask(command.getProcessInstanceId(), taskId, command.getToUserId(), null, command.getRemark());
        DingApproval approval = dingApprovalRepository.findByProcessInstanceId(command.getProcessInstanceId());
        this.refreshFromProcessInstance(approval);
    }

    @Transactional(rollbackFor = Exception.class)
    public void revoke(DingApprovalRevokeCommand command) {
        dingClient.revokeProcessInstance(command.getProcessInstanceId(), null, command.getRemark());
        DingApproval approval = dingApprovalRepository.findByProcessInstanceId(command.getProcessInstanceId());
        this.refreshFromProcessInstance(approval);
    }

    @Transactional(rollbackFor = Exception.class)
    public void refreshFromProcessInstance(DingApproval approval) {
        approvalManager.refreshReview(approval);
  }
}

