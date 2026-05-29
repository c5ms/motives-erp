package com.motiveschina.erp.application.service;

import com.dingtalk.api.response.OapiProcessinstanceGetResponse;
import com.motiveschina.erp.application.common.DingProperties;
import com.motiveschina.erp.application.converter.PurchaseApprovalConverter;
import com.motiveschina.erp.application.converter.ProductionApprovalConverter;
import com.motiveschina.erp.application.converter.QuotationApprovalConverter;
import com.motiveschina.erp.application.converter.BulkBudgetApprovalConverter;
import com.motiveschina.erp.application.converter.MaterialReceiptApprovalConverter;
import com.motiveschina.erp.application.converter.PaymentRequestApprovalConverter;
import com.motiveschina.erp.application.converter.BulkCostApprovalConverter;
import com.motiveschina.erp.application.model.command.DingApprovalCommentCommand;
import com.motiveschina.erp.application.model.command.DingApprovalExecuteCommand;
import com.motiveschina.erp.application.model.command.DingApprovalForwardCommand;
import com.motiveschina.erp.application.model.dto.DingApprovalDetailDto;
import com.motiveschina.erp.application.model.dto.DingApprovalDto;
import com.motiveschina.erp.application.model.query.DingApprovalQuery;
import com.motiveschina.erp.application.manager.ReviewManager;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.approval.*;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.user.context.CurrentUser;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import com.motiveschina.erp.framework.core.Specifications;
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

/**
 * 审批服务。
 * 提供审批查询、执行、转发等操作。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final DingApprovalRepository dingApprovalRepository;
    private final DingUserRepository dingUserRepository;
    private final DingDeptRepository dingDeptRepository;
    private final DingClient dingClient;
    private final ReviewManager reviewManager;
    private final DingProperties dingProperties;
    private final PurchaseApprovalConverter purchaseApprovalConverter;
    private final ProductionApprovalConverter productionApprovalConverter;
    private final QuotationApprovalConverter quotationApprovalConverter;
    private final BulkBudgetApprovalConverter bulkBudgetApprovalConverter;
    private final MaterialReceiptApprovalConverter materialReceiptApprovalConverter;
    private final PaymentRequestApprovalConverter paymentRequestApprovalConverter;
    private final BulkCostApprovalConverter bulkCostApprovalConverter;

    @Transactional(readOnly = true)
    public Page<DingApprovalDto> queryPurchase(DingApprovalQuery query, Pageable pageable) {
        String allExecutedUserIds = null, waitExecutorUserIds = null, executedUserIds = null, originatorUserId = null, ccUserId = null;
        if (!ServiceUtils.getCurrentUser().isAnonymous()) {
            CurrentUser currentUser = ServiceUtils.getCurrentUser();
            DingUser dingUser = dingUserRepository.require(currentUser.getId());
            DingApprovalQuery.DingApprovalScope scope = query.getScope();
            if (DingApprovalQuery.DingApprovalScope.ALL == scope) allExecutedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PENDING == scope) waitExecutorUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PROCESSED == scope) executedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.MY_INITIATED == scope) originatorUserId = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.CC_TO_ME == scope) ccUserId = dingUser.getUserId();
        }
        var spec = buildDingApprovalSpec(query.getProcessInstanceId(), query.getTitle(), query.getStatus(),
            dingProperties.getCode().getPurchase(), query.getBusinessId(), query.getNo(),
            originatorUserId, allExecutedUserIds, waitExecutorUserIds, executedUserIds, ccUserId);
        var page = dingApprovalRepository.findAll(spec, pageable);
        return page.map(purchaseApprovalConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<DingApprovalDto> queryProduction(DingApprovalQuery query, Pageable pageable) {
        String allExecutedUserIds = null, waitExecutorUserIds = null, executedUserIds = null, originatorUserId = null, ccUserId = null;
        if (!ServiceUtils.getCurrentUser().isAnonymous()) {
            CurrentUser currentUser = ServiceUtils.getCurrentUser();
            DingUser dingUser = dingUserRepository.require(currentUser.getId());
            DingApprovalQuery.DingApprovalScope scope = query.getScope();
            if (DingApprovalQuery.DingApprovalScope.ALL == scope) allExecutedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PENDING == scope) waitExecutorUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PROCESSED == scope) executedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.MY_INITIATED == scope) originatorUserId = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.CC_TO_ME == scope) ccUserId = dingUser.getUserId();
        }
        var spec = buildDingApprovalSpec(query.getProcessInstanceId(), query.getTitle(), query.getStatus(),
            dingProperties.getCode().getProduction(), query.getBusinessId(), query.getNo(),
            originatorUserId, allExecutedUserIds, waitExecutorUserIds, executedUserIds, ccUserId);
        var page = dingApprovalRepository.findAll(spec, pageable);
        return page.map(productionApprovalConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<DingApprovalDto> queryQuotation(DingApprovalQuery query, Pageable pageable) {
        String allExecutedUserIds = null, waitExecutorUserIds = null, executedUserIds = null, originatorUserId = null, ccUserId = null;
        if (!ServiceUtils.getCurrentUser().isAnonymous()) {
            CurrentUser currentUser = ServiceUtils.getCurrentUser();
            DingUser dingUser = dingUserRepository.require(currentUser.getId());
            DingApprovalQuery.DingApprovalScope scope = query.getScope();
            if (DingApprovalQuery.DingApprovalScope.ALL == scope) allExecutedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PENDING == scope) waitExecutorUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PROCESSED == scope) executedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.MY_INITIATED == scope) originatorUserId = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.CC_TO_ME == scope) ccUserId = dingUser.getUserId();
        }
        var spec = buildDingApprovalSpec(query.getProcessInstanceId(), query.getTitle(), query.getStatus(),
            dingProperties.getCode().getQuotation(), query.getBusinessId(), query.getNo(),
            originatorUserId, allExecutedUserIds, waitExecutorUserIds, executedUserIds, ccUserId);
        var page = dingApprovalRepository.findAll(spec, pageable);
        return page.map(quotationApprovalConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<DingApprovalDto> queryBudget(DingApprovalQuery query, Pageable pageable) {
        String allExecutedUserIds = null, waitExecutorUserIds = null, executedUserIds = null, originatorUserId = null, ccUserId = null;
        if (!ServiceUtils.getCurrentUser().isAnonymous()) {
            CurrentUser currentUser = ServiceUtils.getCurrentUser();
            DingUser dingUser = dingUserRepository.require(currentUser.getId());
            DingApprovalQuery.DingApprovalScope scope = query.getScope();
            if (DingApprovalQuery.DingApprovalScope.ALL == scope) allExecutedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PENDING == scope) waitExecutorUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PROCESSED == scope) executedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.MY_INITIATED == scope) originatorUserId = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.CC_TO_ME == scope) ccUserId = dingUser.getUserId();
        }
        var spec = buildDingApprovalSpec(query.getProcessInstanceId(), query.getTitle(), query.getStatus(),
            dingProperties.getCode().getBudget(), query.getBusinessId(), query.getNo(),
            originatorUserId, allExecutedUserIds, waitExecutorUserIds, executedUserIds, ccUserId);
        var page = dingApprovalRepository.findAll(spec, pageable);
        return page.map(bulkBudgetApprovalConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<DingApprovalDto> queryReceipt(DingApprovalQuery query, Pageable pageable) {
        String allExecutedUserIds = null, waitExecutorUserIds = null, executedUserIds = null, originatorUserId = null, ccUserId = null;
        if (!ServiceUtils.getCurrentUser().isAnonymous()) {
            CurrentUser currentUser = ServiceUtils.getCurrentUser();
            DingUser dingUser = dingUserRepository.require(currentUser.getId());
            DingApprovalQuery.DingApprovalScope scope = query.getScope();
            if (DingApprovalQuery.DingApprovalScope.ALL == scope) allExecutedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PENDING == scope) waitExecutorUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PROCESSED == scope) executedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.MY_INITIATED == scope) originatorUserId = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.CC_TO_ME == scope) ccUserId = dingUser.getUserId();
        }
        var spec = buildDingApprovalSpec(query.getProcessInstanceId(), query.getTitle(), query.getStatus(),
            dingProperties.getCode().getReceipt(), query.getBusinessId(), query.getNo(),
            originatorUserId, allExecutedUserIds, waitExecutorUserIds, executedUserIds, ccUserId);
        var page = dingApprovalRepository.findAll(spec, pageable);
        return page.map(materialReceiptApprovalConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<DingApprovalDto> queryPayment(DingApprovalQuery query, Pageable pageable) {
        String allExecutedUserIds = null, waitExecutorUserIds = null, executedUserIds = null, originatorUserId = null, ccUserId = null;
        if (!ServiceUtils.getCurrentUser().isAnonymous()) {
            CurrentUser currentUser = ServiceUtils.getCurrentUser();
            DingUser dingUser = dingUserRepository.require(currentUser.getId());
            DingApprovalQuery.DingApprovalScope scope = query.getScope();
            if (DingApprovalQuery.DingApprovalScope.ALL == scope) allExecutedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PENDING == scope) waitExecutorUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PROCESSED == scope) executedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.MY_INITIATED == scope) originatorUserId = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.CC_TO_ME == scope) ccUserId = dingUser.getUserId();
        }
        var spec = buildDingApprovalSpec(query.getProcessInstanceId(), query.getTitle(), query.getStatus(),
            dingProperties.getCode().getPayment(), query.getBusinessId(), query.getNo(),
            originatorUserId, allExecutedUserIds, waitExecutorUserIds, executedUserIds, ccUserId);
        var page = dingApprovalRepository.findAll(spec, pageable);
        return page.map(paymentRequestApprovalConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<DingApprovalDto> queryCost(DingApprovalQuery query, Pageable pageable) {
        String allExecutedUserIds = null, waitExecutorUserIds = null, executedUserIds = null, originatorUserId = null, ccUserId = null;
        if (!ServiceUtils.getCurrentUser().isAnonymous()) {
            CurrentUser currentUser = ServiceUtils.getCurrentUser();
            DingUser dingUser = dingUserRepository.require(currentUser.getId());
            DingApprovalQuery.DingApprovalScope scope = query.getScope();
            if (DingApprovalQuery.DingApprovalScope.ALL == scope) allExecutedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PENDING == scope) waitExecutorUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.PROCESSED == scope) executedUserIds = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.MY_INITIATED == scope) originatorUserId = dingUser.getUserId();
            else if (DingApprovalQuery.DingApprovalScope.CC_TO_ME == scope) ccUserId = dingUser.getUserId();
        }
        var spec = buildDingApprovalSpec(query.getProcessInstanceId(), query.getTitle(), query.getStatus(),
            dingProperties.getCode().getCost(), query.getBusinessId(), query.getNo(),
            originatorUserId, allExecutedUserIds, waitExecutorUserIds, executedUserIds, ccUserId);
        var page = dingApprovalRepository.findAll(spec, pageable);
        return page.map(bulkCostApprovalConverter::toDto);
    }

    @Transactional(readOnly = true)
    public DingApprovalDetailDto getDetail(String processInstanceId) {
        DingApproval approval = dingApprovalRepository.findByProcessInstanceId(processInstanceId);
        if (approval == null) {
            return null;
        }
        Map<String, String> formComponentValues = new TreeMap<>();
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
                DingApprovalDetailDto.TaskDto dto = new DingApprovalDetailDto.TaskDto()
                    .setTaskId(task.getTaskId())
                    .setTaskStatus(task.getTaskStatus() != null ? task.getTaskStatus().name() : null)
                    .setTaskResult(task.getTaskResult() != null ? task.getTaskResult().name() : null)
                    .setUserId(task.getUserId());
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
        if (approval.getOperations() != null) {
            for (DingApprovalOperation record : approval.getOperations()) {
                if (record.getType() != null && allowedOperationTypes.contains(record.getType())) {
                    DingApprovalDetailDto.OperationRecordDto dto = new DingApprovalDetailDto.OperationRecordDto()
                        .setOperationType(record.getType().name())
                        .setUserId(record.getUserId())
                        .setResult(record.getResult() != null ? record.getResult().name() : null)
                        .setRemark(record.getRemark());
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
        List<DingApprovalDetailDto.CcUserDto> ccUsers = new ArrayList<>();
        if (approval.getCcUserIds() != null) {
            for (String userId : approval.getCcUserIds()) {
                if (StringUtils.isNotBlank(userId)) {
                    dingUserRepository.findByUserId(userId)
                        .ifPresent(dingUser -> {
                            DingApprovalDetailDto.CcUserDto ccUser = new DingApprovalDetailDto.CcUserDto()
                                .setUserId(userId)
                                .setUserName(dingUser.getName())
                                .setAvatar(dingUser.getAvatar());
                            ccUsers.add(ccUser);
                        });
                }
            }
        }

        var dto = new DingApprovalDetailDto()
            .setProcessInstanceId(processInstanceId)
            .setTitle(approval.getTitle())
            .setStatus(approval.getStatus() != null ? approval.getStatus().name() : null)
            .setFormComponentValues(formComponentValues)
            .setOperationRecords(operationRecords)
            .setTasks(tasks)
            .setCcUsers(ccUsers);

        if (approval.getCreateAt() != null) {
            dto.setCreateTime(Timestamp.valueOf(approval.getCreateAt()).getTime());
        }
        if (approval.getFinishTime() != null) {
            dto.setFinishTime(Timestamp.valueOf(approval.getFinishTime()).getTime());
        }
        if (approval.getOriginatorUserId() != null) {
            dto.setOriginatorUserId(approval.getOriginatorUserId());
            dingUserRepository.findByUserId(approval.getOriginatorUserId())
                .ifPresent(dingUser -> dto.setOriginatorUserName(dingUser.getName()));
        }
        if (approval.getOriginatorDeptName() != null) {
            dto.setOriginatorDeptName(approval.getOriginatorDeptName());
        }
        if (StringUtils.isNotBlank(approval.getBusinessId())) {
            dto.setBusinessId(approval.getBusinessId());
        }
        if (approval.getBasicInfo() != null && approval.getBasicInfo().getId() != null) {
            dto.setBusinessOrderId(approval.getBasicInfo().getId());
            dto.setBusinessOrderNo(approval.getBasicInfo().getNo() != null ? approval.getBasicInfo().getNo().toString() : null);
            dto.setBusinessOrderType(convertNoTypeToBusinessType(approval.getBasicInfo().getNo().getType()));
        }
        return dto;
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
        DingUser dingUser = dingUserRepository.require(ServiceUtils.getCurrentUser().getId());
        dingClient.addComment(command.getProcessInstanceId(), dingUser.getUserId(), command.getText());
        DingApproval approval = dingApprovalRepository.findByProcessInstanceId(command.getProcessInstanceId());
        refreshFromProcessInstance(approval);
    }

    @Transactional(rollbackFor = Exception.class)
    public void execute(DingApprovalExecuteCommand command) {
        Long taskId = getRunningTaskId(command.getProcessInstanceId());
        dingClient.executeTask(command.getProcessInstanceId(), taskId, command.getResult().name(), ServiceUtils.getDingUser().getUserId(), command.getRemark());
        DingApproval approval = dingApprovalRepository.findByProcessInstanceId(command.getProcessInstanceId());
        refreshFromProcessInstance(approval);
    }

    @Transactional(rollbackFor = Exception.class)
    public void forward(DingApprovalForwardCommand command) {
        Long taskId = getRunningTaskId(command.getProcessInstanceId());
        dingClient.forwardWorkflowTask(command.getProcessInstanceId(), taskId, command.getToUserId(), ServiceUtils.getDingUser().getUserId(), command.getRemark());
        DingApproval approval = dingApprovalRepository.findByProcessInstanceId(command.getProcessInstanceId());
        refreshFromProcessInstance(approval);
    }

    @Transactional(rollbackFor = Exception.class)
    public void refreshFromProcessInstance(DingApproval approval) {
        reviewManager.refreshReview(approval);
    }

    @Transactional(rollbackFor = Exception.class)
    public void refreshAllRunningApprovals() {
        try {
            List<DingApproval> runningApprovals = dingApprovalRepository.findByStatus(DingApprovalStatus.RUNNING);
            for (DingApproval approval : runningApprovals) {
                if (StringUtils.isNotBlank(approval.getProcessInstanceId())) {
                    try {
                        reviewManager.refreshReview(approval);
                        log.info("成功刷新审批，processInstanceId={}", approval.getProcessInstanceId());
                    } catch (Exception e) {
                        log.error("刷新审批失败，processInstanceId={}", approval.getProcessInstanceId(), e);
                    }
                }
            }
            log.info("完成刷新钉钉审批");
        } catch (Exception e) {
            log.error("刷新钉钉审批失败", e);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void refresh(Long id) {
        DingApproval approval = dingApprovalRepository.require(id);
        reviewManager.refreshReview(approval);
    }

    private org.springframework.data.jpa.domain.Specification<DingApproval> buildDingApprovalSpec(String processInstanceId, String title, String status,
                                                                                                  String processCode, String businessId, String no, String originatorUserId,
                                                                                                  String allExecutedUserIds, String waitExecutorUserIds, String executedUserIds, String ccUserId) {
        return Specifications.query(DingApproval.class)
            .and(StringUtils.isNotBlank(processInstanceId), (root, q, b) -> b.like(root.get(DingApproval.Fields.processInstanceId), "%" + processInstanceId + "%"))
            .and(StringUtils.isNotBlank(title), (root, q, b) -> b.like(root.get(DingApproval.Fields.title), "%" + title + "%"))
            .and(StringUtils.isNotBlank(status), (root, q, b) -> {
                try {
                    return b.equal(root.get(DingApproval.Fields.status), DingApprovalStatus.valueOf(status));
                } catch (IllegalArgumentException e) {
                    return b.disjunction();
                }
            })
            .and(StringUtils.isNotBlank(processCode), (root, q, b) -> b.equal(root.get(DingApproval.Fields.processCode), processCode))
            .and(StringUtils.isNotBlank(businessId), (root, q, b) -> b.like(root.get(DingApproval.Fields.businessId), "%" + businessId + "%"))
            .and(StringUtils.isNotBlank(no), (root, q, b) -> {
                var basicInfoPath = root.get(DingApproval.Fields.basicInfo).as(String.class);
                var extractedNo = b.function("JSON_EXTRACT", String.class, basicInfoPath, b.literal("$.no"));
                return b.like(extractedNo.as(String.class), "%" + no + "%");
            })
            .and(StringUtils.isNotBlank(originatorUserId), (root, q, b) -> b.equal(root.get(DingApproval.Fields.originatorUserId), originatorUserId))
            .and(StringUtils.isNotBlank(allExecutedUserIds), (root, q, b) -> b.isTrue(b.function("JSON_CONTAINS", Boolean.class, root.get(DingApproval.Fields.allExecutedUserIds).as(String.class), b.literal("\"" + allExecutedUserIds + "\""))))
            .and(StringUtils.isNotBlank(waitExecutorUserIds), (root, q, b) -> b.isTrue(b.function("JSON_CONTAINS", Boolean.class, root.get(DingApproval.Fields.waitExecutorUserIds).as(String.class), b.literal("\"" + waitExecutorUserIds + "\""))))
            .and(StringUtils.isNotBlank(executedUserIds), (root, q, b) -> b.isTrue(b.function("JSON_CONTAINS", Boolean.class, root.get(DingApproval.Fields.executedUserIds).as(String.class), b.literal("\"" + executedUserIds + "\""))))
            .and(StringUtils.isNotBlank(ccUserId), (root, q, b) -> b.isTrue(b.function("JSON_CONTAINS", Boolean.class, root.get(DingApproval.Fields.ccUserIds).as(String.class), b.literal("\"" + ccUserId + "\""))))
            .getSpec();
    }

    private String convertNoTypeToBusinessType(String noType) {
        if (noType == null) return null;
        return switch (noType) {
            case DomainConstants.BIZ_MATERIAL_PURCHASE_CONTRACT -> "PURCHASE_ORDER";
            case DomainConstants.BIZ_PRODUCTION_CONTRACT -> "PRODUCTION_CONTRACT";
            case DomainConstants.BIZ_BULK_QUOTATION -> "QUOTATION";
            case DomainConstants.BIZ_BULK_BUDGET -> "BULK_BUDGET";
            case DomainConstants.BIZ_MATERIAL_PURCHASE_RECEIPT -> "MATERIAL_RECEIPT";
            case DomainConstants.BIZ_PAYMENT_REQUEST -> "PAYMENT_REQUEST";
            case DomainConstants.BIZ_SHIPMENT_COST -> "BULK_COST";
            default -> noType;
        };
    }
}
