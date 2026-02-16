package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.InventoryTransferOrderDto;
import com.motiveschina.erp.application.model.dto.InventoryTransferOrderItemDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrder;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderItem;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryTransferOrderConverter {

    private final FactoryRepository factoryRepository;
    private final CustomerRepository customerRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final MaterialRepository materialRepository;
    private final ModelMapper modelMapper;

    public InventoryTransferOrderDto toDto(InventoryTransferOrder transfer) {
        if (transfer == null) return null;
        var totalQuantity = transfer.getItem() != null && !transfer.getItem().isEmpty()
            ? transfer.getItem().stream().map(item -> item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO).reduce(BigDecimal.ZERO, BigDecimal::add)
            : BigDecimal.ZERO;
        var sourceFactoryId = transfer.getSourceLocation() != null && transfer.getSourceLocation().getFactory() != null ? transfer.getSourceLocation().getFactory().getId() : null;
        var targetFactoryId = transfer.getTargetLocation() != null && transfer.getTargetLocation().getFactory() != null ? transfer.getTargetLocation().getFactory().getId() : null;
        return new InventoryTransferOrderDto()
            .setId(transfer.getId())
            .setNo(transfer.getNo() != null ? transfer.getNo().toString() : null)
            .setType(transfer.getType())
            .setStyleNo(transfer.getStyleNo())
            .setSourceFactoryId(sourceFactoryId)
            .setSourceFactory(Optional.ofNullable(sourceFactoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setTargetFactoryId(targetFactoryId)
            .setTargetFactory(Optional.ofNullable(targetFactoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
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
        var customerId = item.getCustomer() != null ? item.getCustomer().getId() : null;
        var materialId = item.getMaterial() != null ? item.getMaterial().getId() : null;
        return new InventoryTransferOrderItemDto()
            .setId(item.getId())
            .setSourceInventoryId(item.getSourceInventoryId())
            .setMaterialTransferId(item.getMaterialTransferId())
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrderId(item.getBulkOrderId())
            .setBulkOrder(Optional.ofNullable(item.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setPurchaseOrderId(item.getPurchaseOrderId())
            .setPreparation(Optional.ofNullable(item.getPurchaseOrderId()).flatMap(materialPurchaseOrderRepository::findById).map(o -> modelMapper.map(o, MaterialPurchaseOrderVo.class)).orElse(null))
            .setMaterialId(materialId)
            .setMaterial(Optional.ofNullable(materialId).flatMap(materialRepository::findById).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setStyleNo(item.getStyleNo())
            .setQuantity(item.getQuantity());
    }
}
