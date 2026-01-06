package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DingApprovalDto;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalRepository;
import com.motiveschina.erp.domain.common.user.DingUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DingApprovalConverter {

    private final DingApprovalRepository dingApprovalRepository;
    private final DingUserRepository dingUserRepository;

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
        return DingApprovalDto.builder()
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
            .build();
    }
}

