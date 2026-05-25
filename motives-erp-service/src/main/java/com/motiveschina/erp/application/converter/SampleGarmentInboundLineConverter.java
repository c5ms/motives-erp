package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentInboundLineDto;
import com.motiveschina.erp.domain.sample.inbound.SampleGarmentInboundLine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SampleGarmentInboundLineConverter {

    public SampleGarmentInboundLineDto toDto(SampleGarmentInboundLine entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, SampleGarmentInboundLineDto.class);
        if (entity.getOrder() != null) {
            dto.setOrderId(entity.getOrder().getId());
        }
        return dto;
    }
}