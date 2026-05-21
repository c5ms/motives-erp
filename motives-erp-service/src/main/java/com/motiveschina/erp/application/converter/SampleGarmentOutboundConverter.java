package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentOutboundDto;
import com.motiveschina.erp.application.model.dto.SampleGarmentOutboundLineDto;
import com.motiveschina.erp.domain.sample.outbound.SampleGarmentOutboundOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SampleGarmentOutboundConverter {

    private final SampleGarmentOutboundLineConverter lineConverter;
    private final WarehouseConverter warehouseConverter;

    public SampleGarmentOutboundDto toDto(SampleGarmentOutboundOrder entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, SampleGarmentOutboundDto.class,
            SampleGarmentOutboundOrder.Fields.lines,
            SampleGarmentOutboundOrder.Fields.warehouse);
        dto.setWarehouseId(entity.getWarehouse() != null ? entity.getWarehouse().getId() : null);
        dto.setWarehouse(warehouseConverter.toVo(entity.getWarehouse()));
        if (entity.getLines() != null) {
            List<SampleGarmentOutboundLineDto> lines = entity.getLines().stream()
                .map(lineConverter::toDto)
                .toList();
            dto.setLines(lines);
        }
        return dto;
    }
}