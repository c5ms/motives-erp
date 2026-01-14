package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.StyleDto;
import com.motiveschina.erp.domain.common.style.Style;
import com.motiveschina.erp.domain.common.style.StyleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StyleConverter {

    private final StyleRepository styleRepository;

    public Optional<StyleDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return styleRepository.findById(id).map(this::toDto);
    }

    public StyleDto toDto(Style style) {
        if (style == null) {
            return null;
        }
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        return StyleDto.builder()
            .id(style.getId())
            .version(style.getVersion())
            .customerId(style.getCustomer() != null ? style.getCustomer().getId() : null)
            .customer(customerConverter.toVo(style.getCustomer() != null ? style.getCustomer().getId() : null).orElse(null))
            .styleNo(style.getStyleNo())
            .styleName(style.getStyleName())
            .styleDescription(style.getStyleDescription())
            .remark(style.getRemark())
            .status(style.getStatus())
            .build();
    }
}
