package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CustomsDeclarationFileDto;
import com.motiveschina.erp.domain.customs.SasNptsEmlHead;
import com.motiveschina.erp.domain.customs.SasNptsEmlHeadRepository;
import com.motiveschina.erp.domain.customs.declaration.CustomsDeclarationFile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomsDeclarationFileConverter {

    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;

    public CustomsDeclarationFileDto toDto(CustomsDeclarationFile file) {
        if (file == null) return null;
        CustomsDeclarationFileDto dto = new CustomsDeclarationFileDto();
        dto.setId(file.getId());
        dto.setVersion(file.getVersion());
        dto.setCreateAt(file.getCreateAt());
        dto.setUpdateAt(file.getUpdateAt());
        if (file.getCustomsDeclaration() != null) {
            dto.setCustomsDeclarationId(file.getCustomsDeclaration().getId());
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