package com.motiveschina.erp.application.service;

import com.dingtalk.api.response.OapiProcessinstanceGetResponse;
import com.motiveschina.erp.application.config.DingProperties;
import com.motiveschina.erp.application.model.command.DingApprovalCommentCommand;
import com.motiveschina.erp.application.model.command.DingApprovalExecuteCommand;
import com.motiveschina.erp.application.model.command.DingApprovalForwardCommand;
import com.motiveschina.erp.application.model.dto.DingApprovalDetailDto;
import com.motiveschina.erp.application.model.query.DingApprovalQuery;
import com.motiveschina.erp.application.service.manager.ApprovalManager;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalField;
import com.motiveschina.erp.domain.approval.DingApprovalFilter;
import com.motiveschina.erp.domain.approval.DingApprovalOperation;
import com.motiveschina.erp.domain.approval.DingApprovalOperationType;
import com.motiveschina.erp.domain.approval.DingApprovalTabType;
import com.motiveschina.erp.domain.approval.DingApprovalTask;
import com.motiveschina.erp.domain.approval.DingApprovalRepository;
import com.motiveschina.erp.domain.common.user.DingDeptRepository;
import com.motiveschina.erp.domain.common.user.DingUser;
import com.motiveschina.erp.domain.common.user.DingUserRepository;
import com.motiveschina.erp.framework.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.sql.Timestamp;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final DingApprovalRepository dingApprovalRepository;
    private final DingUserRepository dingUserRepository;
    private final DingDeptRepository dingDeptRepository;
    private final DingClient dingClient;
    private final ApprovalManager approvalManager;
    private final DingProperties dingProperties;

    @Transactional(readOnly = true)
    public Page<DingApproval> queryPurchase(DingApprovalQuery query, Pageable pageable) {
        //todo 查询优化
        var filterBuilder = DingApprovalFilter.builder()
            .processInstanceId(query.getProcessInstanceId())
            .title(query.getTitle())
            .status(query.getStatus())
            .processCode(dingProperties.getCode().getPurchase())
            .businessId(query.getBusinessId())
            .contractNo(query.getContractNo());

        if (!SecurityUtils.isAnonymous()) {
            DingUser user = (DingUser) ServiceUtils.getCurrentUser();
            String currentUserId = user.getUserId();

            DingApprovalTabType tabType = query.getTabType();
            if (DingApprovalTabType.ALL == tabType) {
                filterBuilder.allExecutedUserIds(currentUserId);
            }else if (DingApprovalTabType.PENDING == tabType) {
                filterBuilder.waitExecutorUserIds(currentUserId);
            }else if (DingApprovalTabType.PROCESSED == tabType) {
                filterBuilder.executedUserIds(currentUserId);
            } else if (DingApprovalTabType.MY_INITIATED == tabType) {
                filterBuilder.originatorUserId(currentUserId);
            }else if (DingApprovalTabType.CC_TO_ME == tabType) {
                filterBuilder.ccUserId(currentUserId);
            }
        }

        return dingApprovalRepository.query(filterBuilder.build(), pageable);
    }

    @Transactional(readOnly = true)
    public DingApprovalDetailDto getDetail(String processInstanceId) {
        DingApproval approval = dingApprovalRepository.findByProcessInstanceId(processInstanceId);
        if (approval == null) {
            return null;
        }
        //表单字段
        Map<String, String> formComponentValues = new TreeMap<>();
        if (approval.getFields() != null) {
            for (DingApprovalField field : approval.getFields()) {
                if (StringUtils.isNotBlank(field.getFieldName())) {
                    formComponentValues.put(field.getFieldName(), field.getFieldValue() != null ? field.getFieldValue() : "");
                }
            }
        }
        //审批人列表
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
                    dto.setCreateTime(Timestamp.valueOf(task.getCreateAt()).getTime());
                }
                if (task.getFinishTime() != null) {
                    dto.setFinishTime(Timestamp.valueOf(task.getFinishTime()).getTime());
                }
                if (StringUtils.isNotBlank(task.getUserId())) {
                    dingUserRepository.findByUserId(task.getUserId())
                        .ifPresent(dingUser -> {
                            dto.setDingUserId(dingUser.getId());
                            dto.setUserName(dingUser.getName());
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
            .filter(task -> !"CANCELED".equals(task.getTaskStatus()))
            .sorted(Comparator.comparing((DingApprovalDetailDto.TaskDto t) -> t.getCreateTime() != null ? t.getCreateTime() : 0L))
            .toList();

        List<DingApprovalDetailDto.OperationRecordDto> operationRecords = new ArrayList<>();
        Set<DingApprovalOperationType> allowedOperationTypes = Set.of(
            DingApprovalOperationType.ADD_REMARK,
            DingApprovalOperationType.REDIRECT_PROCESS,
            DingApprovalOperationType.FINISH_PROCESS_INSTANCE,
            DingApprovalOperationType.START_PROCESS_INSTANCE,
            DingApprovalOperationType.REDIRECT_TASK,
            DingApprovalOperationType.TERMINATE_PROCESS_INSTANCE
        );
        //操作人列表
        if (approval.getOperations() != null) {
            for (DingApprovalOperation record : approval.getOperations()) {
                if (record.getType() != null && allowedOperationTypes.contains(record.getType())) {
                    DingApprovalDetailDto.OperationRecordDto dto = DingApprovalDetailDto.OperationRecordDto.builder()
                        .operationType(record.getType().name())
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
        }

        operationRecords = operationRecords.stream()
            .sorted(Comparator.comparing((DingApprovalDetailDto.OperationRecordDto r) -> r.getDate() != null ? r.getDate() : 0L))
            .toList();
        //抄送人列表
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
            builder.createTime(Timestamp.valueOf(approval.getCreateAt()).getTime());
        }
        if (approval.getFinishTime() != null) {
            builder.finishTime(Timestamp.valueOf(approval.getFinishTime()).getTime());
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
                        Method getTaskIdMethod = task.getClass().getMethod("getTaskId");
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
                            Method getTaskidMethod = task.getClass().getMethod("getTaskid");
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
        refreshFromProcessInstance(approval);
    }

    @Transactional(rollbackFor = Exception.class)
    public void execute(DingApprovalExecuteCommand command) {
        Long taskId = getRunningTaskId(command.getProcessInstanceId());
        dingClient.executeTask(command.getProcessInstanceId(), taskId, command.getResult().name(), null, command.getRemark());
        DingApproval approval = dingApprovalRepository.findByProcessInstanceId(command.getProcessInstanceId());
        refreshFromProcessInstance(approval);
    }

    @Transactional(rollbackFor = Exception.class)
    public void forward(DingApprovalForwardCommand command) {
        Long taskId = getRunningTaskId(command.getProcessInstanceId());
        dingClient.forwardWorkflowTask(command.getProcessInstanceId(), taskId, command.getToUserId(), null, command.getRemark());
        DingApproval approval = dingApprovalRepository.findByProcessInstanceId(command.getProcessInstanceId());
        refreshFromProcessInstance(approval);
    }

    @Transactional(rollbackFor = Exception.class)
    public void refreshFromProcessInstance(DingApproval approval) {
        approvalManager.refreshReview(approval);
    }
}


