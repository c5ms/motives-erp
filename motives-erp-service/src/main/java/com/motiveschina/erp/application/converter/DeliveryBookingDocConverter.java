package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliveryBookingFileDto;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeliveryBookingDocConverter {

    /** 统一 File -> DeliveryBookingFileDto 映射（含通用字段与分组锚点） */
    public DeliveryBookingFileDto toFileDto(DeliveryBookingFile file) {
        if (file == null) return null;
        DeliveryBookingFileDto dto = new DeliveryBookingFileDto();
        dto.setId(file.getId());
        dto.setVersion(file.getVersion());
        dto.setCreateAt(file.getCreateAt());
        dto.setUpdateAt(file.getUpdateAt());
        if (file.getDeliveryBooking() != null) {
            dto.setDeliveryBookingId(file.getDeliveryBooking().getId());
        }
        dto.setInvoiceNo(file.getInvoiceNo());
        dto.setSourceType(file.getSourceType());
        dto.setGroupInvoiceNo(file.getGroupInvoiceNo());
        dto.setGroupSplitLabel(file.getGroupSplitLabel());
        dto.setGroupEmlHeadId(file.getGroupEmlHeadId());
        dto.setRemark(file.getRemark());
        return dto;
    }
}
