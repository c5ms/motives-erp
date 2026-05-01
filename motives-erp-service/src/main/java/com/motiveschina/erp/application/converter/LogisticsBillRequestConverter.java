package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.LogisticsBillRequestDeptDto;
import com.motiveschina.erp.application.model.dto.LogisticsBillRequestDto;
import com.motiveschina.erp.application.model.dto.LogisticsBillRequestEntryDto;
import com.motiveschina.erp.application.model.dto.LogisticsBillRequestItemDto;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequest;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestDept;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestEntry;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestItem;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LogisticsBillRequestConverter {

    private final DingDeptRepository dingDeptRepository;

    public LogisticsBillRequestDto toQueryResult(LogisticsBillRequest entity) {
        if (entity == null) return null;
        var dto = new LogisticsBillRequestDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setNo(entity.getNo() != null ? entity.getNo().toString() : null);
        dto.setFeeType(entity.getFeeType());
        dto.setTotalAmount(entity.getTotalAmount());
        dto.setPayeeType(entity.getPayeeType());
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
        dto.setCurrency(entity.getCurrency());
        dto.setStatus(entity.getStatus());
        dto.setPaymentStatus(entity.getPaymentStatus());
        return dto;
    }

    public LogisticsBillRequestDto toDto(LogisticsBillRequest entity) {
        var dto = toQueryResult(entity);
        if (dto == null) return null;
        dto.setLogisticsBillRequestItems(toLogisticsDtos(entity.getItems()));
        dto.setEntries(toEntryDtos(entity.getEntries()));
        dto.setDepts(toDeptDtos(entity.getDepts()));
        return dto;
    }

    public List<LogisticsBillRequestItemDto> toLogisticsDtos(List<LogisticsBillRequestItem> items) {
        if (CollectionUtils.isEmpty(items)) {
            return Collections.emptyList();
        }
        return items.stream().map(this::toLogisticsDto).toList();
    }

    private LogisticsBillRequestItemDto toLogisticsDto(LogisticsBillRequestItem item) {
        if (item == null) return null;
        var dto = new LogisticsBillRequestItemDto();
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
        dto.setSendDate(item.getSendDate());
        dto.setOrigin(item.getOrigin());
        dto.setDestination(item.getDestination());
        dto.setSender(item.getSender());
        dto.setReceiver(item.getReceiver());
        dto.setChargeWeight(item.getChargeWeight());
        dto.setActualWeight(item.getActualWeight());
        dto.setVolume(item.getVolume());
        dto.setQuantity(item.getQuantity());
        dto.setFeeType(item.getFeeType());
        dto.setSettleAmount(item.getSettleAmount());
        dto.setHandler(item.getHandler());
        dto.setAccountNo(item.getAccountNo());
        dto.setProductName(item.getProductName());
        dto.setSenderReference(item.getSenderReference());
        dto.setSenderCompany(item.getSenderCompany());
        dto.setReceiverCompany(item.getReceiverCompany());
        dto.setFreightAmount(item.getFreightAmount());
        dto.setRemoteFee(item.getRemoteFee());
        dto.setOversizeFee(item.getOversizeFee());
        dto.setOtherFee(item.getOtherFee());
        if (item.getStatus() != null) {
            dto.setStatus(item.getStatus().name());
        }
        return dto;
    }

    public List<LogisticsBillRequestEntryDto> toEntryDtos(List<LogisticsBillRequestEntry> entries) {
        if (CollectionUtils.isEmpty(entries)) {
            return Collections.emptyList();
        }
        return entries.stream().map(this::toEntryDto).toList();
    }

    private LogisticsBillRequestEntryDto toEntryDto(LogisticsBillRequestEntry entry) {
        if (entry == null) return null;
        var dto = new LogisticsBillRequestEntryDto();
        dto.setDeptId(entry.getDeptId());
        if (entry.getDeptId() != null) {
            dingDeptRepository.findByDeptId(entry.getDeptId())
                .ifPresent(dept -> dto.setDeptName(dept.getName()));
        }
        if (entry.getCustomer() != null) {
            dto.setCustomerId(entry.getCustomer().getId());
            dto.setCustomerShortName(entry.getCustomer().getShortName());
        }
        dto.setType(entry.getType());
        dto.setAmount(entry.getAmount());
        dto.setTicketCount(entry.getQuantity());
        return dto;
    }

    public List<LogisticsBillRequestDeptDto> toDeptDtos(List<LogisticsBillRequestDept> depts) {
        if (CollectionUtils.isEmpty(depts)) {
            return Collections.emptyList();
        }
        return depts.stream().map(this::toDeptDto).toList();
    }

    private LogisticsBillRequestDeptDto toDeptDto(LogisticsBillRequestDept dept) {
        if (dept == null) return null;
        var dto = new LogisticsBillRequestDeptDto();
        dto.setId(dept.getId());
        dto.setDeptId(dept.getDeptId());
        dto.setDeptName(dept.getDeptName());
        dto.setAmount(dept.getAmount());
        dto.setIsPaid(dept.getIsPaid());
        if (dept.getLogisticsBillRequest() != null) {
            dto.setLogisticsBillRequestId(dept.getLogisticsBillRequest().getId());
            dto.setLogisticsBillRequestNo(dept.getLogisticsBillRequest().getNo() != null
                ? dept.getLogisticsBillRequest().getNo().toString() : null);
        }
        if (dept.getCompany() != null) {
            dto.setCompanyId(dept.getCompany().getId());
            var companyDto = new com.motiveschina.erp.application.model.dto.CompanyDto();
            companyDto.setId(dept.getCompany().getId());
            companyDto.setName(dept.getCompany().getName());
            dto.setCompany(companyDto);
        }
        if (dept.getPaymentRequest() != null) {
            dto.setPaymentRequestId(dept.getPaymentRequest().getId());
        }
        return dto;
    }
}
