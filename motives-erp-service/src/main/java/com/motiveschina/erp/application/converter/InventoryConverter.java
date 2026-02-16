package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.InventoryDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryConverter {

    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;
    private final FactoryRepository factoryRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final ModelMapper modelMapper;

    public InventoryDto toDto(Inventory inventory) {
        if (inventory == null) return null;
        var unit = inventory.getUnit();
        var location = inventory.getLocation();
        var quantity = inventory.getQuantity();
        var ctx = inventory.getCtx();
        var materialId = unit != null && unit.getMaterial() != null ? unit.getMaterial().getId() : null;
        var supplierId = unit != null && unit.getSupplier() != null ? unit.getSupplier().getId() : null;
        var factoryId = location != null && location.getFactory() != null ? location.getFactory().getId() : null;
        var bulkOrderId = ctx != null ? ctx.getBulkOrderId() : null;
        var purchaseOrderId = ctx != null ? ctx.getPurchaseOrderId() : null;
        return new InventoryDto()
            .setId(inventory.getId())
            .setStatus(inventory.getStatus())
            .setSource(ctx != null ? ctx.getSource() : null)
            .setType(unit != null ? unit.getType() : null)
            .setMaterialId(materialId)
            .setSupplierId(supplierId)
            .setUnitPrice(unit != null ? unit.getUnitPrice() : null)
            .setLocationType(location != null ? location.getType() : null)
            .setFactoryId(factoryId)
            .setTotalQty(quantity != null ? quantity.getTotalQty() : null)
            .setAvailableQty(quantity != null ? quantity.getAvailableQty() : null)
            .setLockedQty(quantity != null ? quantity.getLockedQty() : null)
            .setTotalValue(inventory.getTotalValue())
            .setEmpty(inventory.isEmpty())
            .setShared(inventory.isShared())
            .setLocked(inventory.isLocked())
            .setStockInTime(inventory.getStockInTime())
            .setStockOutTime(inventory.getStockOutTime())
            .setMaterial(Optional.ofNullable(materialId).flatMap(materialRepository::findById).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setFactory(Optional.ofNullable(factoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setBulkOrder(Optional.ofNullable(bulkOrderId).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setPurchaseOrder(Optional.ofNullable(purchaseOrderId).flatMap(materialPurchaseOrderRepository::findById).map(o -> modelMapper.map(o, MaterialPurchaseOrderVo.class)).orElse(null));
    }
}

