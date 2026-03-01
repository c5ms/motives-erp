package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.InventoryTransferOrderDto;
import com.motiveschina.erp.application.model.dto.InventoryTransferOrderItemDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrder;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderItem;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class InventoryTransferOrderConverter {

    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final ModelMapper modelMapper;

    public InventoryTransferOrderDto toDto(InventoryTransferOrder transfer) {
        if (transfer == null) return null;
        var totalQuantity = transfer.getItem() != null && !transfer.getItem().isEmpty()
            ? transfer.getItem().stream().map(item -> item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO).reduce(BigDecimal.ZERO, BigDecimal::add)
            : BigDecimal.ZERO;
        var sourceFactory = transfer.getSourceLocation() != null ? transfer.getSourceLocation().getFactory() : null;
        var targetFactory = transfer.getTargetLocation() != null ? transfer.getTargetLocation().getFactory() : null;
        return new InventoryTransferOrderDto()
            .setId(transfer.getId())
            .setNo(transfer.getNo() != null ? transfer.getNo().toString() : null)
            .setType(transfer.getType())
            
            .setStyleId(transfer.getStyle() != null ? transfer.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(transfer.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null))
            .setSourceFactoryId(sourceFactory != null ? sourceFactory.getId() : null)
            .setSourceFactory(Optional.ofNullable(sourceFactory).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setTargetFactoryId(targetFactory != null ? targetFactory.getId() : null)
            .setTargetFactory(Optional.ofNullable(targetFactory).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setQuantity(totalQuantity)
            .setStatus(transfer.getStatus())
            .setRemark(transfer.getRemark())
            .setItems(toItemDtos(transfer.getItem()))
            .setCreateAt(transfer.getCreateAt());
    }

    private List<InventoryTransferOrderItemDto> toItemDtos(List<InventoryTransferOrderItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public InventoryTransferOrderItemDto toItemDto(InventoryTransferOrderItem item) {
        if (item == null) return null;
        return new InventoryTransferOrderItemDto()
            .setId(item.getId())
            .setSourceInventoryId(item.getSourceInventoryId())
            .setMaterialTransferId(item.getMaterialTransferId())
            .setCustomerId(item.getCustomer() != null ? item.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(item.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrderId(item.getBulkOrderId())
            .setBulkOrder(Optional.ofNullable(item.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setPurchaseOrderId(item.getPurchaseOrderId())
            .setPurchaseOrder(Optional.ofNullable(item.getPurchaseOrderId()).flatMap(materialPurchaseOrderRepository::findById).map(o -> modelMapper.map(o, MaterialPurchaseOrderVo.class)).orElse(null))
            .setMaterialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .setMaterial(Optional.ofNullable(item.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setStyleId(item.getStyle() != null ? item.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(item.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null))
            
            .setQuantity(item.getQuantity());
    }
}
