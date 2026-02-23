package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.InventoryDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.develop.order.SampleOrderRepository;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor

public class InventoryConverter {

    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final SampleOrderRepository sampleOrderRepository;
    private final ModelMapper modelMapper;

    public InventoryDto toDto(Inventory inventory) {
        if (inventory == null) return null;
        var unit = inventory.getUnit();
        var location = inventory.getLocation();
        var quantity = inventory.getQuantity();
        var ctx = inventory.getCtx();
        return new InventoryDto()
            .setId(inventory.getId())
            .setStatus(inventory.getStatus())
            .setSource(ctx.getSource())
            .setType(unit.getType())
            .setUnitPrice(unit.getUnitPrice())
            .setLocationType(location.getType())
            .setTotalQty(quantity.getTotalQty())
            .setAvailableQty(quantity.getAvailableQty())
            .setLockedQty(quantity.getLockedQty())
            .setTotalValue(inventory.getTotalValue())
            .setEmpty(inventory.isEmpty())
            .setShared(inventory.isShared())
            .setLocked(inventory.isLocked())
            .setStockInTime(inventory.getStockInTime())
            .setStockOutTime(inventory.getStockOutTime())

            // 客户
            .setCustomerId(Optional.ofNullable(ctx.getCustomer()).map(AbstractDomainRoot::getId).orElse(null))
            .setCustomer(Optional.ofNullable(ctx.getCustomer()).map(s -> modelMapper.map(s, CustomerVo.class)).orElse(null))

            // 供应商
            .setSupplierId(Optional.ofNullable(unit.getSupplier()).map(AbstractDomainRoot::getId).orElse(null))
            .setSupplier(Optional.ofNullable(unit.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))

            // 物料
            .setMaterialId(Optional.ofNullable(unit.getMaterial()).map(AbstractDomainRoot::getId).orElse(null))
            .setMaterial(Optional.ofNullable(unit.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))

            // 工厂
            .setFactoryId(Optional.ofNullable(location.getFactory()).map(AbstractDomainRoot::getId).orElse(null))
            .setFactory(Optional.ofNullable(location.getFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))

            // 大货订单
            .setBulkOrderId(ctx.getBulkOrderId())
            .setBulkOrder(Optional.ofNullable(ctx.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map((element) -> modelMapper.map(element, BulkOrderVo.class)).orElse(null))

            // 采购单
            .setPurchaseOrderId(ctx.getPurchaseOrderId())
            .setPurchaseOrder(Optional.ofNullable(ctx.getPurchaseOrderId()).flatMap(materialPurchaseOrderRepository::findById).map(o -> modelMapper.map(o, MaterialPurchaseOrderVo.class)).orElse(null))

            // 打样单
            .setSampleOrderId(ctx.getSampleOrderId())
            .setSampleOrder(Optional.ofNullable(ctx.getSampleOrderId()).flatMap(sampleOrderRepository::findById).map(o -> modelMapper.map(o, SampleOrderVo.class)).orElse(null))

            // 成衣/样衣信息
            .setStyleNo(unit.getStyleNo())
            .setColor(unit.getColor())
            .setSize(unit.getSize());
    }
}

