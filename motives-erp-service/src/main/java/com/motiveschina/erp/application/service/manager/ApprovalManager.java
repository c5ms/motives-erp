package com.motiveschina.erp.application.service.manager;

import com.dingtalk.api.request.OapiProcessinstanceCreateRequest;
import com.dingtalk.api.response.OapiProcessinstanceGetResponse;
import com.motiveschina.erp.application.config.DingProperties;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.approval.*;
import com.motiveschina.erp.domain.common.user.DingUser;
import com.motiveschina.erp.domain.purchase.PurchaseContract;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApprovalManager {

    private final DingClient dingClient;
    private final DingProperties dingProperties;
    private final DingApprovalRepository dingApprovalRepository;

    @Transactional
    public void startPurchaseProcessInstance(PurchaseContract contract) {
        DingUser user = (DingUser) ServiceUtils.getCurrentUser();
        var formComponentValues = new ArrayList<OapiProcessinstanceCreateRequest.FormComponentValueVo>();
        var processCode = dingProperties.getProcess().getPurchase();
        String title ="客户"+ contract.getCustomer().getShortName() +
            "&" +
            contract.getSupplier().getShortName() +
            "的采购合同";
        formComponentValues.add(DingClient.buildTextComponent(title, "标题"));
        formComponentValues.add(DingClient.buildTextComponent(contract.getNo() != null ? contract.getNo().toString() : "", "合同编号"));
        formComponentValues.add(DingClient.buildTextComponent(contract.getAmount() != null && contract.getAmount().getTotalAmountWithTax() != null
            ? contract.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString() : "0.00", "完税金额"));
        formComponentValues.add(DingClient.buildTextComponent(contract.getCustomer() != null ? contract.getCustomer().getShortName() : "", "客户"));
        formComponentValues.add(DingClient.buildTextComponent(contract.getSupplier() != null ? contract.getSupplier().getShortName() : "", "供应商"));
        var detailText = buildPurchaseDetailText(contract);
        formComponentValues.add(DingClient.buildTextComponent(detailText, "采购明细"));

        var dingApproval = new DingApproval();
        dingApproval.setProcessCode(processCode);
        dingApproval.setTitle(title);
        dingApproval.setOriginatorUserId(user.getUserId());
        dingApproval.setStatus(DingApprovalStatus.RUNNING);
        dingApproval.getBasicInfo().setContractNo(contract.getNo().toString());
        dingApproval.getBasicInfo().setName(DingApprovalConstant.PURCHASE_CONTRACT);
        //发起钉钉审批
        String processInstanceId = dingClient.startProcessInstance(processCode, user.getUserId(), user.getDeptId(), formComponentValues);
        dingApproval.setProcessInstanceId(processInstanceId);
        this.refreshFromProcessInstance(dingApproval);
    }
    private String buildPurchaseDetailText(PurchaseContract contract) {
        if (CollectionUtils.isEmpty(contract.getEntries())) {
            return "";
        }
        var lines = new ArrayList<String>();
        lines.add("物料\t\t颜色\t\t尺码\t\t数量\t\t单价\t\t金额");
        for (var entry : contract.getEntries()) {
            var materialName = entry.getMaterial() != null ? entry.getMaterial().getName() : "";
            var materialColor = entry.getMaterialColor() != null ? entry.getMaterialColor() : "";
            var materialSize = entry.getMaterialSize() != null ? entry.getMaterialSize() : "";
            var quantity = entry.getQuantity() != null ? entry.getQuantity().setScale(2, RoundingMode.HALF_UP).toString().toString() : "0";
            var unitPrice = entry.getUnitPrice() != null ? entry.getUnitPrice().setScale(2, RoundingMode.HALF_UP).toString() : "0.00";
            var amount = entry.getAmount() != null && entry.getAmount().getTotalAmountWithTax() != null
                ? entry.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString() : "0.00";
            var line = String.format("%s\t%s\t%s\t%s\t%s\t%s",
                materialName, materialColor, materialSize, quantity, unitPrice, amount);
            lines.add(line);
        }
        return String.join("\n", lines);
    }

    @Transactional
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
        //处理回调业务结果
        handleApprovalResult(approval);
        dingApprovalRepository.save(approval);
    }

    private void handleApprovalResult(DingApproval approval) {
        if (DingApprovalStatus.COMPLETED == approval.getStatus() || DingApprovalStatus.TERMINATED == approval.getStatus()) {


            String approvalName = approval.getBasicInfo().getName();
                if (DingApprovalConstant.PURCHASE_CONTRACT.equals(approvalName)) {

                } else if (DingApprovalConstant.PRODUCTION_CONTRACT.equals(approvalName)) {

                }
        }
    }



}
