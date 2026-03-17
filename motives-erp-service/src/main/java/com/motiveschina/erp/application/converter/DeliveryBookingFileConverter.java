package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliveryBookingFileDto;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeliveryBookingFileConverter {

    public DeliveryBookingFileDto toDto(DeliveryBookingFile file) {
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
        dto.setGoodType(file.getGoodType());
        dto.setGroupInvoiceNo(file.getGroupInvoiceNo());
        dto.setGroupSplitLabel(file.getGroupSplitLabel());
        dto.setGroupEmlHeadId(file.getGroupEmlHeadId());
        dto.setRemark(file.getRemark());
        return dto;
    }
}
