package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CustomsAcceptanceDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.shipment.customs.CustomsAcceptance;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomsAcceptanceConverter {

    private final ModelMapper modelMapper;

    public CustomsAcceptanceDto toDto(CustomsAcceptance customsAcceptance) {
        if (customsAcceptance == null) return null;
        var dto = modelMapper.map(customsAcceptance, CustomsAcceptanceDto.class);
        if (customsAcceptance.getCustomer() != null) {
            dto.setCustomerId(customsAcceptance.getCustomer().getId());
            dto.setCustomer(modelMapper.map(customsAcceptance.getCustomer(), CustomerVo.class));
        }
        if (customsAcceptance.getBuyer() != null) {
            dto.setBuyerId(customsAcceptance.getBuyer().getId());
            dto.setBuyer(modelMapper.map(customsAcceptance.getBuyer(), CompanyVo.class));
        }
        if (customsAcceptance.getSeller() != null) {
            dto.setSellerId(customsAcceptance.getSeller().getId());
            dto.setSeller(modelMapper.map(customsAcceptance.getSeller(), CompanyVo.class));
        }
        return dto;
    }
}
