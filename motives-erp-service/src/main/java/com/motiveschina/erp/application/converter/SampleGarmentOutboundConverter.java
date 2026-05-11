package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentOutboundDto;
import com.motiveschina.erp.application.model.dto.SampleGarmentOutboundItemDto;
import com.motiveschina.erp.application.model.vo.WarehouseVo;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentOutbound;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SampleGarmentOutboundConverter {

    private final SampleGarmentOutboundItemConverter itemConverter;
    private final WarehouseConverter warehouseConverter;

    public SampleGarmentOutboundDto toDto(SampleGarmentOutbound entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, SampleGarmentOutboundDto.class,
            SampleGarmentOutbound.Fields.items,
            SampleGarmentOutbound.Fields.warehouse);
        dto.setWarehouseId(entity.getWarehouse() != null ? entity.getWarehouse().getId() : null);
        dto.setWarehouse(warehouseConverter.toVo(entity.getWarehouse()));
        if (entity.getItems() != null) {
            List<SampleGarmentOutboundItemDto> items = entity.getItems().stream()
                .map(itemConverter::toDto)
                .toList();
            dto.setItems(items);
        }
        return dto;
    }
}