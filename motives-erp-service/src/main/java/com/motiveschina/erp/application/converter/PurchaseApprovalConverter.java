package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DingApprovalDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.domain.sys.user.DingUser;
import com.motiveschina.erp.domain.sys.user.DingUserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor

public class PurchaseApprovalConverter {

    private final DingUserRepository dingUserRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final ModelMapper modelMapper;

    public DingApprovalDto toDto(DingApproval dingApproval) {
        if (dingApproval == null) {
            return null;
        }
        Map<String, String> fieldMap = new HashMap<>();
        if (dingApproval.getFields() != null) {
            for (var field : dingApproval.getFields()) {
                if (field.getFieldName() != null) {
                    fieldMap.put(field.getFieldName(), field.getFieldValue());
                }
            }
        }
        String originatorUserName = null;
        if (dingApproval.getOriginatorUserId() != null) {
            originatorUserName = dingUserRepository.findByUserId(dingApproval.getOriginatorUserId())
                .map(user -> user.getName())
                .orElse(null);
        }

        var dto = new DingApprovalDto()
            .setId(dingApproval.getId())
            .setVersion(dingApproval.getVersion())
            .setProcessInstanceId(dingApproval.getProcessInstanceId())
            .setBusinessId(dingApproval.getBusinessId())
            .setTitle(dingApproval.getTitle())
            .setStatus(dingApproval.getStatus() != null ? dingApproval.getStatus().name() : null)
            .setOriginatorUserId(dingApproval.getOriginatorUserId())
            .setOriginatorUserName(originatorUserName)
            .setOriginatorDeptName(dingApproval.getOriginatorDeptName())
            .setResult(dingApproval.getResult() != null ? dingApproval.getResult().name() : null)
            .setBizAction(dingApproval.getBizAction() != null ? dingApproval.getBizAction().name() : null)
            .setFieldMap(fieldMap)
            .setCreateAt(dingApproval.getCreateAt())
            .setFinishTime(dingApproval.getFinishTime())
            .setUpdateAt(dingApproval.getUpdateAt())
            .setWaitExecutorUserIds(dingApproval.getWaitExecutorUserIds() != null ? new ArrayList<>(dingApproval.getWaitExecutorUserIds()) : null);

        if (dingApproval.getWaitExecutorUserIds() != null && !dingApproval.getWaitExecutorUserIds().isEmpty()) {
            dto.setWaitExecutorUserNames(dingUserRepository.findByUserIdIn(dingApproval.getWaitExecutorUserIds())
                .stream().map(DingUser::getName).collect(Collectors.toList()));
        }

        if (dingApproval.getBasicInfo() != null && dingApproval.getBasicInfo().getId() != null) {
            materialPurchaseContractRepository.findById(dingApproval.getBasicInfo().getId()).ifPresent(contract -> {
                dto.setContractNo(contract.getNo() != null ? contract.getNo().toString() : null);
                var supplierId = contract.getSupplier() != null ? contract.getSupplier().getId() : null;
                var customerId = contract.getCustomer() != null ? contract.getCustomer().getId() : null;
                dto.setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null));
                dto.setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null));
                if (contract.getAmount() != null) {
                    dto.setTaxAmount(contract.getAmount().getTaxAmount());
                    dto.setTotalAmountWithTax(contract.getAmount().getTotalAmountWithTax());
                }
                dto.setCurrency(contract.getCurrency());
            });
        }

        return dto;
    }
}

