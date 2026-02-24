package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.StyleDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.sys.style.Style;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StyleConverter {

    private final ModelMapper modelMapper;

    public StyleDto toDto(Style style) {
        if (style == null) return null;
        return modelMapper.map(style, StyleDto.class);
    }
}
