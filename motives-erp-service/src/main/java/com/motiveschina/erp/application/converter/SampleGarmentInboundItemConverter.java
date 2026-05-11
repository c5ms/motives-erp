package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentInboundItemDto;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentInboundItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SampleGarmentInboundItemConverter {

    private final StyleConverter styleConverter;
    private final CustomerConverter customerConverter;

    public SampleGarmentInboundItemDto toDto(SampleGarmentInboundItem entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, SampleGarmentInboundItemDto.class,
            SampleGarmentInboundItem.Fields.style,
            SampleGarmentInboundItem.Fields.customer);
        dto.setStyleId(entity.getStyle() != null ? entity.getStyle().getId() : null);
        dto.setCustomerId(entity.getCustomer() != null ? entity.getCustomer().getId() : null);
        if (entity.getStyle() != null) {
            dto.setStyle(styleConverter.toDto(entity.getStyle()));
        }
        if (entity.getCustomer() != null) {
            dto.setCustomer(customerConverter.toDto(entity.getCustomer()));
        }
        return dto;
    }
}