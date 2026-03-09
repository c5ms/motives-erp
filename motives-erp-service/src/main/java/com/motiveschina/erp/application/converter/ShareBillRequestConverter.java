package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ShareBillRequestDto;
import com.motiveschina.erp.application.model.dto.ShareLogisticsBillDto;
import com.motiveschina.erp.domain.financial.ShareBillRequest;
import com.motiveschina.erp.domain.financial.ShareLogisticsBill;
import com.motiveschina.erp.domain.sys.user.DingDeptRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ShareBillRequestConverter {

    private final DingDeptRepository dingDeptRepository;

    public ShareBillRequestDto toQueryResult(ShareBillRequest entity) {
        if (entity == null) return null;
        var dto = new ShareBillRequestDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setNo(entity.getNo() != null ? entity.getNo().toString() : null);
        dto.setFeeType(entity.getFeeType());
        dto.setTotalAmount(entity.getTotalAmount());
        dto.setPayeeType(entity.getPayeeType());
        if (entity.getCompany() != null) {
            dto.setCompanyId(entity.getCompany().getId());
            var companyVo = new com.motiveschina.erp.application.model.dto.CompanyDto();
            companyVo.setId(entity.getCompany().getId());
            companyVo.setName(entity.getCompany().getName());
            dto.setCompanyVo(companyVo);
        }
        if (entity.getForwarder() != null) {
            dto.setForwarderId(entity.getForwarder().getId());
            var forwarderVo = new com.motiveschina.erp.application.model.dto.ForwarderDto();
            forwarderVo.setId(entity.getForwarder().getId());
            forwarderVo.setShortName(entity.getForwarder().getShortName());
            forwarderVo.setName(entity.getForwarder().getName());
            dto.setForwarderVo(forwarderVo);
        }
        dto.setAdvancePayment(entity.getAdvancePayment());
        dto.setRemark(entity.getRemark());
        dto.setStatus(entity.getStatus());
        return dto;
    }

    public ShareBillRequestDto toDto(ShareBillRequest entity) {
        var dto = toQueryResult(entity);
        if (dto == null) return null;
        dto.setLogisticsBills(toLogisticsDtos(entity.getLogisticsBills()));
        return dto;
    }

    public List<ShareLogisticsBillDto> toLogisticsDtos(List<ShareLogisticsBill> items) {
        if (CollectionUtils.isEmpty(items)) {
            return Collections.emptyList();
        }
        return items.stream().map(this::toLogisticsDto).toList();
    }

    private ShareLogisticsBillDto toLogisticsDto(ShareLogisticsBill item) {
        if (item == null) return null;
        var dto = new ShareLogisticsBillDto();
        dto.setId(item.getId());
        dto.setDeptId(item.getDeptId());
        if (item.getDeptId() != null) {
            dingDeptRepository.findByDeptId(item.getDeptId())
                .ifPresent(dept -> dto.setDeptName(dept.getName()));
        }
        if (item.getCustomer() != null) {
            dto.setCustomerId(item.getCustomer().getId());
            dto.setCustomerShortName(item.getCustomer().getShortName());
        }
        if (item.getForwarder() != null) {
            dto.setForwarderId(item.getForwarder().getId());
            dto.setForwarderShortName(item.getForwarder().getShortName());
        }
        dto.setWaybillNo(item.getWaybillNo());
        dto.setBusinessDate(item.getBusinessDate());
        dto.setOrigin(item.getOrigin());
        dto.setDestination(item.getDestination());
        dto.setSender(item.getSender());
        dto.setReceiver(item.getReceiver());
        dto.setChargeWeight(item.getChargeWeight());
        dto.setActualWeight(item.getActualWeight());
        dto.setVolume(item.getVolume());
        dto.setQuantity(item.getQuantity());
        dto.setFeeType(item.getFeeType());
        dto.setOriginalAmount(item.getOriginalAmount());
        dto.setDiscountAmount(item.getDiscountAmount());
        dto.setSettleAmount(item.getSettleAmount());
        if (item.getStatus() != null) {
            dto.setStatus(item.getStatus().name());
        }
        return dto;
    }
}

