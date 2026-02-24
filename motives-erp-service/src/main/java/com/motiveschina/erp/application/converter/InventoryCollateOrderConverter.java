package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.InventoryCollateOrderDto;
import com.motiveschina.erp.application.model.dto.InventoryCollateOrderItemDto;
import com.motiveschina.erp.domain.inventory.InventoryCollateOrder;
import com.motiveschina.erp.domain.inventory.InventoryCollateOrderItem;
import com.motiveschina.erp.domain.inventory.InventoryCollateOrderRepository;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryCollateOrderConverter {

    private final InventoryCollateOrderRepository inventoryCollateOrderRepository;
    private final InventoryRepository inventoryRepository;

    public Optional<InventoryCollateOrderDto> toDto(Long id) {
        if (id == null) return Optional.empty();
        return inventoryCollateOrderRepository.findById(id).map(this::toDto);
    }

    public InventoryCollateOrderDto toDto(InventoryCollateOrder order) {
        if (order == null) return null;
        return new InventoryCollateOrderDto()
            .setId(order.getId())
            .setNo(order.getNo() != null ? order.getNo().toString() : null)
            .setPlanStartDate(order.getPlanStartDate())
            .setPlanEndDate(order.getPlanEndDate())
            .setActualEndDate(order.getActualEndDate())
            .setStatus(order.getStatus())
            .setRemark(order.getRemark())
            .setItems(toItemDtos(order.getItems()))
            .setCreateAt(order.getCreateAt())
            .setUpdateAt(order.getUpdateAt())
            ;
    }

    private List<InventoryCollateOrderItemDto> toItemDtos(List<InventoryCollateOrderItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        var inventoryConverter = SpringUtil.getBean(InventoryConverter.class);
        return items.stream().map(item -> toItemDto(item, inventoryConverter)).toList();
    }

    public InventoryCollateOrderItemDto toItemDto(InventoryCollateOrderItem item) {
        if (item == null) return null;
        var inventoryConverter = SpringUtil.getBean(InventoryConverter.class);
        return toItemDto(item, inventoryConverter);
    }

    private InventoryCollateOrderItemDto toItemDto(InventoryCollateOrderItem item, InventoryConverter inventoryConverter) {
        if (item == null) return null;
        var inventory = item.getInventoryId() != null
            ? inventoryConverter.toDto(inventoryRepository.require(item.getInventoryId())) : null;
        return new InventoryCollateOrderItemDto()
            .setId(item.getId())
            .setInventoryId(item.getInventoryId())
            .setInventory(inventory)
            .setQuantity(item.getQuantity())
            ;
    }
}
