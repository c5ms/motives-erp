package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentInboundDto;
import com.motiveschina.erp.application.model.dto.SampleGarmentInboundLineDto;
import com.motiveschina.erp.domain.sample.inbound.SampleGarmentInboundOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SampleGarmentInboundConverter {

    private final SampleGarmentInboundLineConverter lineConverter;
    private final StyleConverter styleConverter;
    private final CustomerConverter customerConverter;
    private final WarehouseConverter warehouseConverter;

    public SampleGarmentInboundDto toDto(SampleGarmentInboundOrder entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, SampleGarmentInboundDto.class,
            SampleGarmentInboundOrder.Fields.lines,
            SampleGarmentInboundOrder.Fields.style,
            SampleGarmentInboundOrder.Fields.customer,
            SampleGarmentInboundOrder.Fields.warehouse);
        dto.setStyleId(entity.getStyle() != null ? entity.getStyle().getId() : null);
        dto.setStyle(styleConverter.toVo(entity.getStyle()));
        dto.setCustomerId(entity.getCustomer() != null ? entity.getCustomer().getId() : null);
        dto.setCustomer(customerConverter.toVo(entity.getCustomer()));
        dto.setWarehouseId(entity.getWarehouse() != null ? entity.getWarehouse().getId() : null);
        dto.setWarehouse(warehouseConverter.toVo(entity.getWarehouse()));
        if (entity.getLines() != null) {
            List<SampleGarmentInboundLineDto> lines = entity.getLines().stream()
                .map(lineConverter::toDto)
                .toList();
            dto.setLines(lines);
        }
        return dto;
    }
}