package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.InventoryDto;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryConverter {

    private final InventoryRepository inventoryRepository;

    public Optional<InventoryDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return inventoryRepository.findById(id).map(this::toDto);
    }

    public InventoryDto toDto(Inventory inventory) {
        if (inventory == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);

        var unit = inventory.getUnit();
        var location = inventory.getLocation();
        var quantity = inventory.getQuantity();
        var ctx = inventory.getCtx();

        return InventoryDto.builder()
            .id(inventory.getId())
            .status(inventory.getStatus())
            .source(ctx != null ? ctx.getSource() : null)
            .type(unit != null ? unit.getType() : null)
            .materialId(unit != null && unit.getMaterial() != null ? unit.getMaterial().getId() : null)
            .supplierId(unit != null && unit.getSupplier() != null ? unit.getSupplier().getId() : null)
            .unitPrice(unit != null ? unit.getUnitPrice() : null)
            .locationType(location != null ? location.getType() : null)
            .factoryId(location != null && location.getFactory() != null ? location.getFactory().getId() : null)
            .locationSupplierId(location != null && location.getSupplier() != null ? location.getSupplier().getId() : null)
            .totalQty(quantity != null ? quantity.getTotalQty() : null)
            .availableQty(quantity != null ? quantity.getAvailableQty() : null)
            .lockedQty(quantity != null ? quantity.getLockedQty() : null)
            .totalValue(inventory.getTotalValue())
            .empty(inventory.isEmpty())
            .shared(inventory.isShared())
            .locked(inventory.isLocked())
            .stockInTime(inventory.getStockInTime())
            .stockOutTime(inventory.getStockOutTime())
            .material(unit != null && unit.getMaterial() != null ? materialConverter.toVo(unit.getMaterial()) : null)
            .supplier(unit != null && unit.getSupplier() != null ? supplierConverter.toVo(unit.getSupplier()) : null)
            .factory(location != null && location.getFactory() != null ? factoryConverter.toVo(location.getFactory()) : null)
            .locationSupplier(location != null && location.getSupplier() != null ? supplierConverter.toVo(location.getSupplier()) : null)
            .bulkOrder(ctx != null && ctx.getBulkOrderId() != null ? bulkOrderConverter.toVo(ctx.getBulkOrderId()).orElse(null) : null)
            .build();
    }
}

