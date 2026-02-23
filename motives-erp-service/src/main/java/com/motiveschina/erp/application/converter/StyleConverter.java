package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.StyleDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.sys.style.Style;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor

public class StyleConverter {

    private final ModelMapper modelMapper;

    public StyleDto toDto(Style style) {
        if (style == null) return null;
        var dto = modelMapper.map(style, StyleDto.class);
        if (style.getCustomer() != null) {
            dto.setCustomerId(style.getCustomer().getId());
            dto.setCustomer(modelMapper.map(style.getCustomer(), CustomerVo.class));
        }
        return dto;
    }
}
