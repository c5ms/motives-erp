package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CustomsDeclarationDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.customs.declaration.CustomsDeclaration;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomsDeclarationConverter {

    private final ModelMapper modelMapper;

    public CustomsDeclarationDto toDto(CustomsDeclaration declaration) {
        if (declaration == null) return null;
        var dto = modelMapper.map(declaration, CustomsDeclarationDto.class);
        if (declaration.getCustomer() != null) {
            dto.setCustomerId(declaration.getCustomer().getId());
            dto.setCustomer(modelMapper.map(declaration.getCustomer(), CustomerVo.class));
        }
        if (declaration.getBuyer() != null) {
            dto.setBuyerId(declaration.getBuyer().getId());
            dto.setBuyer(modelMapper.map(declaration.getBuyer(), CompanyVo.class));
        }
        if (declaration.getSeller() != null) {
            dto.setSellerId(declaration.getSeller().getId());
            dto.setSeller(modelMapper.map(declaration.getSeller(), CompanyVo.class));
        }
        return dto;
    }
}