package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialTransferDto;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrder;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderRepository;
import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import com.motiveschina.erp.domain.material.transfer.MaterialTransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialTransferConverter {

    private final MaterialTransferRepository materialTransferRepository;
    private final InventoryTransferOrderRepository inventoryTransferOrderRepository;

    public Optional<MaterialTransferDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialTransferRepository.findById(id).map(this::toDto);
    }

    public MaterialTransferDto toDto(MaterialTransfer transfer) {
        if (transfer == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var materialPrepOrderConverter = SpringUtil.getBean(MaterialPrepOrderConverter.class);

        InventoryTransferOrder inventoryTransfer = null;
        if (transfer.getInventoryTransferOrderId() != null) {
            inventoryTransfer = inventoryTransferOrderRepository.findById(transfer.getInventoryTransferOrderId()).orElse(null);
        }

        return MaterialTransferDto.builder()
            .id(transfer.getId())
            .requestId(transfer.getRequest() != null ? transfer.getRequest().getId() : null)
            .materialId(transfer.getMaterial() != null ? transfer.getMaterial().getId() : null)
            .material(materialConverter.toVo(transfer.getMaterial() != null ? transfer.getMaterial().getId() : null).orElse(null))
            .supplierId(transfer.getSupplier() != null ? transfer.getSupplier().getId() : null)
            .supplier(transfer.getSupplier() != null ? supplierConverter.toVo(transfer.getSupplier().getId()).orElse(null) : null)
            .customerId(transfer.getCustomer() != null ? transfer.getCustomer().getId() : null)
            .customer(transfer.getCustomer() != null ? customerConverter.toVo(transfer.getCustomer().getId()).orElse(null) : null)
            .bulkOrderId(transfer.getBulkOrderId())
            .bulkOrder(transfer.getBulkOrderId() != null ? bulkOrderConverter.toVo(transfer.getBulkOrderId()).orElse(null) : null)
            .preparationId(transfer.getPreparationId())
            .preparation(transfer.getPreparationId() != null ? materialPrepOrderConverter.toVo(transfer.getPreparationId()).orElse(null) : null)
            .inventoryId(transfer.getInventoryId())
            .inventoryTransferOrderId(transfer.getInventoryTransferOrderId())
            .inventoryTransferOrderNo(inventoryTransfer != null && inventoryTransfer.getNo() != null ? inventoryTransfer.getNo().toString() : null)
            .inventoryTransferOrderStatus(inventoryTransfer != null ? inventoryTransfer.getStatus() : null)
            .inventorySourceFactory(inventoryTransfer != null && inventoryTransfer.getSourceLocation() != null
                ? factoryConverter.toVo(inventoryTransfer.getSourceLocation().getFactory().getId()).orElse(null)
                : null)
            .inventoryTargetFactory(inventoryTransfer != null && inventoryTransfer.getTargetLocation() != null
                ? factoryConverter.toVo(inventoryTransfer.getTargetLocation().getFactory().getId()).orElse(null)
                : null)
            .locationType(inventoryTransfer != null && inventoryTransfer.getSourceLocation() != null
                ? inventoryTransfer.getSourceLocation().getType()
                : null)
            .targetLocationType(inventoryTransfer != null && inventoryTransfer.getTargetLocation() != null
                ? inventoryTransfer.getTargetLocation().getType()
                : null)
            .transferQty(transfer.getTransferQty())
            .effectiveQty(transfer.getEffectiveQty())
            .receivedQty(transfer.getReceivedQty())
            .deliveryDate(transfer.getDeliveryDate())
            .originalFactoryId(transfer.getOriginalFactory() != null ? transfer.getOriginalFactory().getId() : null)
            .originalFactory(transfer.getOriginalFactory() != null ? factoryConverter.toVo(transfer.getOriginalFactory().getId()).orElse(null) : null)
            .receiveFactoryId(transfer.getReceiveFactory() != null ? transfer.getReceiveFactory().getId() : null)
            .receiveFactory(transfer.getReceiveFactory() != null ? factoryConverter.toVo(transfer.getReceiveFactory().getId()).orElse(null) : null)
            .currency(transfer.getCurrency())
            .unitPrice(transfer.getUnitPrice())
            .remark(transfer.getRemark())
            .build();
    }

}
