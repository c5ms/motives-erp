package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialTransferDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderRepository;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialTransferConverter {

    private final InventoryTransferOrderRepository inventoryTransferOrderRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final ModelMapper modelMapper;

    public MaterialTransferDto toDto(MaterialTransfer transfer) {
        if (transfer == null) return null;
        var inventoryTransfer = Optional.ofNullable(transfer.getInventoryTransferOrderId()).flatMap(inventoryTransferOrderRepository::findById).orElse(null);
        var src = inventoryTransfer != null ? inventoryTransfer.getSourceLocation() : null;
        var tgt = inventoryTransfer != null ? inventoryTransfer.getTargetLocation() : null;
        var srcFactory = src != null ? src.getFactory() : null;
        var tgtFactory = tgt != null ? tgt.getFactory() : null;
        return modelMapper.map(transfer, MaterialTransferDto.class)
            .setMaterial(Optional.ofNullable(transfer.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setSupplier(Optional.ofNullable(transfer.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setCustomer(Optional.ofNullable(transfer.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrder(Optional.ofNullable(transfer.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setPurchaseOrder(Optional.ofNullable(transfer.getPurchaseOrderId()).flatMap(materialPurchaseOrderRepository::findById).map(o -> modelMapper.map(o, MaterialPurchaseOrderVo.class)).orElse(null))
            .setStyleId(transfer.getStyle() != null ? transfer.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(transfer.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null))
            .setInventoryTransferOrderNo(inventoryTransfer != null && inventoryTransfer.getNo() != null ? inventoryTransfer.getNo().toString() : null)
            .setInventoryTransferOrderStatus(inventoryTransfer != null ? inventoryTransfer.getStatus() : null)
            .setInventorySourceFactory(Optional.ofNullable(srcFactory).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setInventoryTargetFactory(Optional.ofNullable(tgtFactory).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setLocationType(src != null ? src.getType() : null)
            .setTargetLocationType(tgt != null ? tgt.getType() : null)
            .setOriginalFactory(Optional.ofNullable(transfer.getOriginalFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setReceiveFactory(Optional.ofNullable(transfer.getReceiveFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
    }
}
