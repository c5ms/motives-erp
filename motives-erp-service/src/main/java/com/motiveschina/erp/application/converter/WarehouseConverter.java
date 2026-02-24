package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.WarehouseDto;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.sys.warehouse.Warehouse;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class WarehouseConverter {

    private final ModelMapper modelMapper;

    public WarehouseDto toDto(Warehouse warehouse) {
        if (warehouse == null) return null;
        return modelMapper.map(warehouse, WarehouseDto.class)
            .setFactoryId(warehouse.getFactory() != null ? warehouse.getFactory().getId() : null)
            .setFactory(Optional.ofNullable(warehouse.getFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setForwarderId(warehouse.getForwarder() != null ? warehouse.getForwarder().getId() : null)
            .setForwarder(Optional.ofNullable(warehouse.getForwarder()).map(f -> modelMapper.map(f, ForwarderVo.class)).orElse(null));
    }
}
