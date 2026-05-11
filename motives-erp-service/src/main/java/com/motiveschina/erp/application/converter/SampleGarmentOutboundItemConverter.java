package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentOutboundItemDto;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentOutboundItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SampleGarmentOutboundItemConverter {

    private final StockConverter stockConverter;

    public SampleGarmentOutboundItemDto toDto(SampleGarmentOutboundItem entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, SampleGarmentOutboundItemDto.class);
        if (entity.getStock() != null) {
            dto.setStockId(entity.getStock().getId());
        }
        dto.setStock(stockConverter.toDto(entity.getStock()));
        return dto;
    }
}