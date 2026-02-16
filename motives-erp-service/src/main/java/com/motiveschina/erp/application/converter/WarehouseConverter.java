package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.WarehouseDto;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.sys.warehouse.Warehouse;
import com.motiveschina.erp.domain.sys.warehouse.WarehouseRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WarehouseConverter {

    private final WarehouseRepository warehouseRepository;
    private final FactoryRepository factoryRepository;
    private final ForwarderRepository forwarderRepository;
    private final ModelMapper modelMapper;

    public WarehouseDto toDto(Warehouse warehouse) {
        if (warehouse == null) return null;
        var factoryId = warehouse.getFactory() != null ? warehouse.getFactory().getId() : null;
        var forwarderId = warehouse.getForwarder() != null ? warehouse.getForwarder().getId() : null;
        return modelMapper.map(warehouse, WarehouseDto.class)
            .setFactoryId(factoryId)
            .setFactory(Optional.ofNullable(factoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setForwarderId(forwarderId)
            .setForwarder(Optional.ofNullable(forwarderId).flatMap(forwarderRepository::findById).map(f -> modelMapper.map(f, ForwarderVo.class)).orElse(null));
    }
}
