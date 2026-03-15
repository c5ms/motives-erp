package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.StyleDto;
import com.motiveschina.erp.application.model.vo.SysFileVo;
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
}
