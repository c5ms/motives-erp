package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DingApprovalDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalRepository;
import com.motiveschina.erp.domain.common.user.DingUser;
import com.motiveschina.erp.domain.common.user.DingUserRepository;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseApprovalConverter {

    private final DingApprovalRepository dingApprovalRepository;
    private final DingUserRepository dingUserRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final CustomerConverter customerConverter;
    private final SupplierConverter supplierConverter;

    public Optional<DingApprovalDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return dingApprovalRepository.findById(id).map(this::toDto);
    }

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

        DingApprovalDto.DingApprovalDtoBuilder builder = DingApprovalDto.builder()
            .id(dingApproval.getId())
            .version(dingApproval.getVersion())
            .processInstanceId(dingApproval.getProcessInstanceId())
            .businessId(dingApproval.getBusinessId())
            .title(dingApproval.getTitle())
            .status(dingApproval.getStatus() != null ? dingApproval.getStatus().name() : null)
            .originatorUserId(dingApproval.getOriginatorUserId())
            .originatorUserName(originatorUserName)
            .originatorDeptName(dingApproval.getOriginatorDeptName())
            .result(dingApproval.getResult() != null ? dingApproval.getResult().name() : null)
            .bizAction(dingApproval.getBizAction() != null ? dingApproval.getBizAction().name() : null)
            .fieldMap(fieldMap)
            .createAt(dingApproval.getCreateAt())
            .finishTime(dingApproval.getFinishTime())
            .updateAt(dingApproval.getUpdateAt())
            .waitExecutorUserIds(dingApproval.getWaitExecutorUserIds() != null ? new ArrayList<>(dingApproval.getWaitExecutorUserIds()) : null);

        if (dingApproval.getWaitExecutorUserIds() != null && !dingApproval.getWaitExecutorUserIds().isEmpty()) {
            List<String> waitExecutorUserNames = dingUserRepository.findByUserIdIn(dingApproval.getWaitExecutorUserIds())
                .stream()
                .map(DingUser::getName)
                .collect(Collectors.toList());
            builder.waitExecutorUserNames(waitExecutorUserNames);
        }

        if (dingApproval.getBasicInfo() != null && dingApproval.getBasicInfo().getId() != null) {
            materialPurchaseContractRepository.findById(dingApproval.getBasicInfo().getId())
                .ifPresent(contract -> {
                    builder.contractNo(contract.getNo() != null ? contract.getNo().toString() : null);
                    if (contract.getSupplier() != null) {
                        SupplierVo supplierVo = supplierConverter.toVo(contract.getSupplier());
                        builder.supplier(supplierVo);
                    }
                    if (contract.getCustomer() != null) {
                        CustomerVo customerVo = customerConverter.toVo(contract.getCustomer());
                        builder.customer(customerVo);
                    }
                    if (contract.getAmount() != null) {
                        builder.taxAmount(contract.getAmount().getTaxAmount());
                        builder.totalAmountWithTax(contract.getAmount().getTotalAmountWithTax());
                    }
                    builder.currency(contract.getCurrency());
                });
        }

        return builder.build();
    }
}

