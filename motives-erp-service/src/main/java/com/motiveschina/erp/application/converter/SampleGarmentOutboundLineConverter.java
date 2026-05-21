package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentOutboundLineDto;
import com.motiveschina.erp.domain.sample.outbound.SampleGarmentOutboundLine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SampleGarmentOutboundLineConverter {

    private final StockConverter stockConverter;

    public SampleGarmentOutboundLineDto toDto(SampleGarmentOutboundLine entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, SampleGarmentOutboundLineDto.class,
            SampleGarmentOutboundLine.Fields.order,
            SampleGarmentOutboundLine.Fields.stock);
        if (entity.getOrder() != null) {
            dto.setOrderId(entity.getOrder().getId());
        }
        if (entity.getStock() != null) {
            dto.setStockId(entity.getStock().getId());
            dto.setStock(stockConverter.toDto(entity.getStock()));
        }
        return dto;
    }
}