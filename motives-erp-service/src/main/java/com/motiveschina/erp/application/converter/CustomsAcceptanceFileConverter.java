package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CustomsAcceptanceFileDto;
import com.motiveschina.erp.domain.shipment.singwindow.SasNptsEmlHead;
import com.motiveschina.erp.domain.shipment.singwindow.SasNptsEmlHeadRepository;
import com.motiveschina.erp.domain.shipment.customs.CustomsAcceptanceFile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomsAcceptanceFileConverter {

    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;

    public CustomsAcceptanceFileDto toDto(CustomsAcceptanceFile file) {
        if (file == null) return null;
        CustomsAcceptanceFileDto dto = new CustomsAcceptanceFileDto();
        dto.setId(file.getId());
        dto.setVersion(file.getVersion());
        dto.setCreateAt(file.getCreateAt());
        dto.setUpdateAt(file.getUpdateAt());
        if (file.getCustomsAcceptance() != null) {
            dto.setCustomsAcceptanceId(file.getCustomsAcceptance().getId());
        }
        dto.setInvoiceNo(file.getInvoiceNo());
        dto.setGoodType(file.getGoodType());
        dto.setGroupInvoiceNo(file.getGroupInvoiceNo());
        dto.setGroupSplitLabel(file.getGroupSplitLabel());
        dto.setGroupEmlHeadId(file.getGroupEmlHeadId());
        if (file.getGroupEmlHeadId() != null) {
            SasNptsEmlHead emlHead = sasNptsEmlHeadRepository.findById(file.getGroupEmlHeadId()).orElse(null);
            if (emlHead != null) {
                dto.setGroupEmlNo(emlHead.getEmlNo());
            }
        }
        dto.setRemark(file.getRemark());
        return dto;
    }
}
