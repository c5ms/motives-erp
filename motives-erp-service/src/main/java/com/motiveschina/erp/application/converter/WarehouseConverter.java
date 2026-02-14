package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.WarehouseDto;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.common.warehouse.Warehouse;
import com.motiveschina.erp.domain.common.warehouse.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WarehouseConverter {

    private final WarehouseRepository warehouseRepository;
    private final FactoryConverter factoryConverter;
    private final ForwarderConverter forwarderConverter;

    public Optional<WarehouseDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return warehouseRepository.findById(id).map(this::toDto);
    }

    public WarehouseDto toDto(Warehouse warehouse) {
        if (warehouse == null) {
            return null;
        }
        var dto = WarehouseDto.builder()
            .id(warehouse.getId())
            .version(warehouse.getVersion())
            .name(warehouse.getName())
            .nameEn(warehouse.getNameEn())
            .shortName(warehouse.getShortName())
            .address(warehouse.getAddress())
            .addressEn(warehouse.getAddressEn())
            .contactName(warehouse.getContactName())
            .contactPhone(warehouse.getContactPhone())
            .remark(warehouse.getRemark())
            .type(warehouse.getType())
            .status(warehouse.getStatus())
            .build();
        if (warehouse.getFactory() != null) {
            dto.setFactoryId(warehouse.getFactory().getId());
            dto.setFactory(factoryConverter.toVo(warehouse.getFactory()));
        }
        if (warehouse.getForwarder() != null) {
            dto.setForwarderId(warehouse.getForwarder().getId());
            dto.setForwarder(forwarderConverter.toVo(warehouse.getForwarder()));
        }
        return dto;
    }
}
