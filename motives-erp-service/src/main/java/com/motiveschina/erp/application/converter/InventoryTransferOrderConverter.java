package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.InventoryTransferOrderDto;
import com.motiveschina.erp.application.model.dto.InventoryTransferOrderItemDto;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrder;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderItem;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryTransferOrderConverter {

    private final InventoryTransferOrderRepository inventoryTransferOrderRepository;

    public Optional<InventoryTransferOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return inventoryTransferOrderRepository.findById(id).map(this::toDto);
    }

    public InventoryTransferOrderDto toDto(InventoryTransferOrder transfer) {
        if (transfer == null) {
            return null;
        }
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);

        // 计算总数量
        var totalQuantity = transfer.getItem() != null && !transfer.getItem().isEmpty()
            ? transfer.getItem().stream()
                .map(item -> item.getQuantity() != null ? item.getQuantity() : java.math.BigDecimal.ZERO)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add)
            : java.math.BigDecimal.ZERO;

        return InventoryTransferOrderDto.builder()
            .id(transfer.getId())
            .no(transfer.getNo() != null ? transfer.getNo().toString() : null)
            .type(transfer.getType())
            .styleNo(transfer.getStyleNo())
            .sourceFactoryId(transfer.getSourceLocation() != null && transfer.getSourceLocation().getFactory() != null
                ? transfer.getSourceLocation().getFactory().getId() : null)
            .sourceFactory(transfer.getSourceLocation() != null && transfer.getSourceLocation().getFactory() != null
                ? factoryConverter.toVo(transfer.getSourceLocation().getFactory().getId()).orElse(null) : null)
            .targetFactoryId(transfer.getTargetLocation() != null && transfer.getTargetLocation().getFactory() != null
                ? transfer.getTargetLocation().getFactory().getId() : null)
            .targetFactory(transfer.getTargetLocation() != null && transfer.getTargetLocation().getFactory() != null
                ? factoryConverter.toVo(transfer.getTargetLocation().getFactory().getId()).orElse(null) : null)
            .quantity(totalQuantity)
            .status(transfer.getStatus())
            .remark(transfer.getRemark())
            .items(toItemDtos(transfer.getItem()))
            .createAt(transfer.getCreateAt())
            .build();
    }

    private List<InventoryTransferOrderItemDto> toItemDtos(List<InventoryTransferOrderItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        var inventoryConverter = SpringUtil.getBean(InventoryConverter.class);
        return items.stream().map(item -> toItemDto(item, inventoryConverter)).toList();
    }

    public InventoryTransferOrderItemDto toItemDto(InventoryTransferOrderItem item) {
        if (item == null) {
            return null;
        }
        var inventoryConverter = SpringUtil.getBean(InventoryConverter.class);
        return toItemDto(item, inventoryConverter);
    }

    private InventoryTransferOrderItemDto toItemDto(InventoryTransferOrderItem item, InventoryConverter inventoryConverter) {
        if (item == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var materialPrepOrderConverter = SpringUtil.getBean(MaterialPrepOrderConverter.class);

        return InventoryTransferOrderItemDto.builder()
            .id(item.getId())
            .sourceInventoryId(item.getSourceInventoryId() != null ? item.getSourceInventoryId() : null)
            .materialTransferId(item.getMaterialTransferId())
            .customerId(item.getCustomer() != null ? item.getCustomer().getId() : null)
            .customer(item.getCustomer() != null ? customerConverter.toVo(item.getCustomer().getId()).orElse(null) : null)
            .bulkOrderId(item.getBulkOrderId())
            .bulkOrder(item.getBulkOrderId() != null ? bulkOrderConverter.toVo(item.getBulkOrderId()).orElse(null) : null)
            .preparationId(item.getPreparationId())
            .preparation(item.getPreparationId() != null ? materialPrepOrderConverter.toVo(item.getPreparationId()).orElse(null) : null)
            .materialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .material(item.getMaterial() != null ? materialConverter.toVo(item.getMaterial().getId()).orElse(null) : null)
            .styleNo(item.getStyleNo())
            .quantity(item.getQuantity())
            .build();
    }

}
