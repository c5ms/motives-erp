package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentInboundDto;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentInbound;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SampleGarmentInboundConverter {

    private final SampleGarmentInboundItemConverter itemConverter;
    private final WarehouseConverter warehouseConverter;

    public SampleGarmentInboundDto toDto(SampleGarmentInbound entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, SampleGarmentInboundDto.class,
            SampleGarmentInbound.Fields.items, SampleGarmentInbound.Fields.warehouse);
        dto.setWarehouseId(entity.getWarehouse() != null ? entity.getWarehouse().getId() : null);
        dto.setWarehouse(warehouseConverter.toVo(entity.getWarehouse()));
        dto.setItems(entity.getItems() != null ?
            entity.getItems().stream().map(itemConverter::toDto).collect(Collectors.toList()) :
            null);
        return dto;
    }
}