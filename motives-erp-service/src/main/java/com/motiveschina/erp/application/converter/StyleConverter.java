package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.StyleDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.sys.style.Style;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class StyleConverter {

    public StyleDto toDto(Style style) {
        if (style == null) return null;
        var dto = BeanUtil.copyProperties(style, StyleDto.class);
        dto.setCustomerId(Optional.ofNullable(style.getCustomer()).map(c -> c.getId()).orElse(null));
        dto.setCustomer(Optional.ofNullable(style.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setStyleImageFileId(Optional.ofNullable(style.getStyleImageFile()).map(f -> f.getId()).orElse(null));
        dto.setStyleImageFile(Optional.ofNullable(style.getStyleImageFile()).map(f -> BeanUtil.copyProperties(f, SysFileVo.class)).orElse(null));
        return dto;
    }
}
