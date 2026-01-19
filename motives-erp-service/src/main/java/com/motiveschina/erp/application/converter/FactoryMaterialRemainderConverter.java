package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.FactoryMaterialRemainderDto;
import com.motiveschina.erp.application.model.dto.FactoryMaterialRemainderItemDto;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainder;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainderItem;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FactoryMaterialRemainderConverter {

    private final FactoryMaterialRemainderRepository factoryMaterialRemainderRepository;

    public Optional<FactoryMaterialRemainderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return factoryMaterialRemainderRepository.findById(id).map(this::toDto);
    }

    public FactoryMaterialRemainderDto toDto(FactoryMaterialRemainder remainder) {
        if (remainder == null) {
            return null;
        }
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var productionScheduleConverter = SpringUtil.getBean(ProductionScheduleConverter.class);
        return FactoryMaterialRemainderDto.builder()
            .id(remainder.getId())
            .version(remainder.getVersion())
            .factoryId(remainder.getFactory() != null ? remainder.getFactory().getId() : null)
            .factory(factoryConverter.toVo(remainder.getFactory() != null ? remainder.getFactory().getId() : null).orElse(null))
            .productionScheduleId(remainder.getProductionSchedule() != null ? remainder.getProductionSchedule().getId() : null)
            .productionSchedule(productionScheduleConverter.toVo(remainder.getProductionSchedule() != null ? remainder.getProductionSchedule().getId() : null).orElse(null))
            .bulkOrderId(remainder.getBulkOrderId())
            .materialId(remainder.getMaterial() != null ? remainder.getMaterial().getId() : null)
            .material(materialConverter.toVo(remainder.getMaterial() != null ? remainder.getMaterial().getId() : null).orElse(null))
            .receiveQty(remainder.getReceiveQty())
            .consumeQty(remainder.getConsumeQty())
            .remainQty(remainder.getRemainQty())
            .businessDescription(remainder.getBusinessDescription())
            .factoryDescription(remainder.getFactoryDescription())
            .actualBaseUnitQty(remainder.getActualBaseUnitQty())
            .actualPurchaseUnitQty(remainder.getActualPurchaseUnitQty())
            .status(remainder.getStatus())
            .items(toItemDtos(remainder.getItems()))
            .createAt(remainder.getCreateAt())
            .updateAt(remainder.getUpdateAt())
            .build();
    }

    private List<FactoryMaterialRemainderItemDto> toItemDtos(List<FactoryMaterialRemainderItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public FactoryMaterialRemainderItemDto toItemDto(FactoryMaterialRemainderItem item) {
        if (item == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        return FactoryMaterialRemainderItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .inventoryId(item.getInventoryId())
            .materialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .material(materialConverter.toVo(item.getMaterial() != null ? item.getMaterial().getId() : null).orElse(null))
            .receiveQty(item.getReceiveQty())
            .consumeQty(item.getConsumeQty())
            .remainQty(item.getRemainQty())
            .actualBaseUnitQty(item.getActualBaseUnitQty())
            .actualPurchaseUnitQty(item.getActualPurchaseUnitQty())
            .build();
    }
}
