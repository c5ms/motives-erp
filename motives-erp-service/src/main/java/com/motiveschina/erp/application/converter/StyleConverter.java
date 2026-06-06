package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MissingDeclarationElementDto;
import com.motiveschina.erp.application.model.dto.StyleDto;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.sys.style.Style;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StyleConverter {

    private final ModelMapper modelMapper;

    public StyleDto toDto(Style style) {
        if (style == null) return null;
        var dto = modelMapper.map(style, StyleDto.class);
        dto.setStyleImageFileId(Optional.ofNullable(style.getStyleImageFile()).map(f -> f.getId()).orElse(null));
        dto.setStyleImageFile(Optional.ofNullable(style.getStyleImageFile()).map(f -> modelMapper.map(f, SysFileVo.class)).orElse(null));
        return dto;
    }

    public StyleVo toVo(Style style) {
        if (style == null) return null;
        return modelMapper.map(style, StyleVo.class);
    }

    public MissingDeclarationElementDto toMissingDeclarationElementDto(Style style) {
        if (style == null) return null;
        var dto = new MissingDeclarationElementDto();
        dto.setType(GoodType.BULK);
        dto.setEntityId(style.getId());
        dto.setEntityCode(style.getBulkStyleNo());
        dto.setEntityName(style.getStyleName());
        dto.setHsCode(style.getHsCode());
        dto.setGdsModelDesc(style.getGdsModelDesc());
        dto.setCustomsUnit(style.getCustomsUnit());
        dto.setDomesticSource(style.getDomesticSource());
        return dto;
    }
}
