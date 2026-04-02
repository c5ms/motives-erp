package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeclarationElementTemplateDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.declaration.element.DeclarationElementTemplate;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DeclarationElementTemplateConverter {

    private final ModelMapper modelMapper;

    public DeclarationElementTemplateDto toDto(DeclarationElementTemplate template) {
        if (template == null) return null;
        var dto = modelMapper.map(template, DeclarationElementTemplateDto.class);
        dto.setStyleId(Optional.ofNullable(template.getStyle()).map(AbstractDomainRoot::getId).orElse(null));
        dto.setStyle(Optional.ofNullable(template.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null));
        dto.setMaterialId(Optional.ofNullable(template.getMaterial()).map(AbstractDomainRoot::getId).orElse(null));
        dto.setMaterial(Optional.ofNullable(template.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null));
        return dto;
    }
}
