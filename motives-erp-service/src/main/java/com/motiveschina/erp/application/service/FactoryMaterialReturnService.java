package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.FactoryMaterialReturnDto;
import com.motiveschina.erp.application.model.dto.FactoryMaterialReturnItemDto;
import com.motiveschina.erp.application.model.query.FactoryMaterialReturnQuery;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.inventory.InventoryFilter;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryStatus;
import com.motiveschina.erp.domain.production.FactoryMaterialReturn;
import com.motiveschina.erp.domain.production.FactoryMaterialReturnFilter;
import com.motiveschina.erp.domain.production.FactoryMaterialReturnRepository;
import com.motiveschina.erp.domain.order.BulkOrder;
import com.motiveschina.erp.domain.order.BulkOrderRepository;
import com.motiveschina.erp.domain.order.BulkOrderStatus;
import com.motiveschina.erp.domain.plan.bulk.BulkMaterialRepository;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.production.FactoryMaterialReturnStatus;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FactoryMaterialReturnService {

    private final FactoryMaterialReturnRepository factoryMaterialReturnRepository;
    private final FactoryRepository factoryRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryManager inventoryManager;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialScheduleRepository materialScheduleRepository;

    @Transactional(readOnly = true)
    public Page<FactoryMaterialReturn> query(FactoryMaterialReturnQuery query, Pageable pageable) {
        var filter = FactoryMaterialReturnFilter.builder()
            .factoryId(query.getFactoryId())
            .no(query.getNo())
            .verifyDateStart(query.getVerifyDateStart())
            .verifyDateEnd(query.getVerifyDateEnd())
            .status(query.getStatus())
            .build();
        return factoryMaterialReturnRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialReturn save(FactoryMaterialReturnDto dto) {
        var returnSlip = Optional.ofNullable(dto.getId())
            .map(factoryMaterialReturnRepository::require)
            .orElseGet(() -> {
                var factory = factoryRepository.require(dto.getFactoryId());
                var newReturnSlip = FactoryMaterialReturn.create(factory, dto.getVerifyDate());
                newReturnSlip.setNo(ServiceUtils.nextNo(NoType.FACTORY_MATERIAL_RETURN));
                return newReturnSlip;
            });

        if (dto.getVerifier() != null) {
            returnSlip.setVerifier(dto.getVerifier());
        }

        if (dto.getRemark() != null) {
            returnSlip.setRemark(dto.getRemark());
        }

        return factoryMaterialReturnRepository.save(returnSlip);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var returnSlip = factoryMaterialReturnRepository.require(id);
        AssertionUtils.must(returnSlip.canDelete(), "只有草稿或撤销状态的核料单可以删除");
        factoryMaterialReturnRepository.delete(returnSlip);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialReturn submit(Long id) {
        var returnSlip = factoryMaterialReturnRepository.require(id);
        returnSlip.submit();
        returnSlip.getItems().forEach(item -> {
        //    inventoryManager.calculateMaterial(item.getInventoryId(), item.getCurrentStockQty().subtract(item.getActualStockQty()));
        });
        return factoryMaterialReturnRepository.save(returnSlip);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialReturn revoke(Long id) {
        var returnSlip = factoryMaterialReturnRepository.require(id);
        returnSlip.revoke();
     //   returnSlip.getItems().forEach(item -> inventoryManager.invalidate(item.getInventoryId()));
        return factoryMaterialReturnRepository.save(returnSlip);
    }

    @Transactional(readOnly = true)
    public List<Inventory> queryAvailableInventories(Long returnSlipId) {
        var returnSlip = factoryMaterialReturnRepository.require(returnSlipId);
        var filter = InventoryFilter.builder()
            .factoryId(returnSlip.getFactory().getId())
            .status(InventoryStatus.NORMAL)
            .empty(false)
            .build();
        return inventoryRepository.query(filter, Sort.by("id"));
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialReturn addItemsFromInventories(Long returnSlipId, List<Long> inventoryIds) {
        var returnSlip = factoryMaterialReturnRepository.require(returnSlipId);
        var inventories = inventoryRepository.findAllById(inventoryIds);
        for (var inventory : inventories) {
            var productionUseQty = calculateProductionUseQty(inventory);
            returnSlip.addItemFromInventory(inventory, productionUseQty);
        }
        return factoryMaterialReturnRepository.save(returnSlip);
    }

    @Transactional(readOnly = true)
    public List<BulkOrder> listAvailableOrders(Long returnSlipId) {
        var returnSlip = factoryMaterialReturnRepository.require(returnSlipId);
        var factoryId = returnSlip.getFactory().getId();
        var existingBulkOrderIds = returnSlip.getItems().stream()
            .map(item -> {
                if (item.getInventoryId() == null) {
                    return null;
                }
                var inventory = inventoryRepository.findById(item.getInventoryId()).orElse(null);
                return inventory != null && inventory.getCtx() != null ? inventory.getCtx().getBulkOrderId() : null;
            })
            .filter(Objects::nonNull)
            .collect(java.util.stream.Collectors.toSet());
        var allInventories = inventoryRepository.query(
            InventoryFilter.builder()
                .factoryId(factoryId)
                .status(InventoryStatus.NORMAL)
                .empty(false)
                .build(),
            Sort.by("id")
        );
        var orderIds = allInventories.stream()
            .map(inventory -> inventory.getCtx() != null ? inventory.getCtx().getBulkOrderId() : null)
            .filter(Objects::nonNull)
            .distinct()
            .filter(orderId -> !existingBulkOrderIds.contains(orderId))
            .toList();
        if (orderIds.isEmpty()) {
            return List.of();
        }
        return bulkOrderRepository.findAllById(orderIds).stream()
            .filter(order -> order.getStatus() == BulkOrderStatus.EFFECTIVE)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialReturn addItemsFromOrders(Long returnSlipId, List<Long> orderIds) {
        var returnSlip = factoryMaterialReturnRepository.require(returnSlipId);
        var factoryId = returnSlip.getFactory().getId();
        for (var orderId : orderIds) {
            var inventories = inventoryRepository.findByBulkOrderIdAndFactoryIdAndStatus(orderId, factoryId, InventoryStatus.NORMAL);
            for (var inventory : inventories) {
                if (returnSlip.getItems().stream().anyMatch(item -> Objects.equals(item.getInventoryId(), inventory.getId()))) {
                    continue;
                }
                var productionUseQty = calculateProductionUseQty(inventory);
                returnSlip.addItemFromInventory(inventory, productionUseQty);
            }
        }
        return factoryMaterialReturnRepository.save(returnSlip);
    }

    private BigDecimal calculateProductionUseQty(Inventory inventory) {
        if (inventory.getCtx() == null) {
            return BigDecimal.ZERO;
        }
        var bulkOrderId = inventory.getCtx().getBulkOrderId();
        var materialScheduleId = inventory.getCtx().getMaterialScheduleId();
        if (bulkOrderId == null || materialScheduleId == null) {
            return BigDecimal.ZERO;
        }
        var materialSchedule = materialScheduleRepository.findById(materialScheduleId).orElse(null);
        if (materialSchedule == null) {
            return BigDecimal.ZERO;
        }
        var bulkMaterialId = materialSchedule.getBulkMaterialId();
        if (bulkMaterialId == null) {
            return BigDecimal.ZERO;
        }
        var bulkOrder = bulkOrderRepository.findById(bulkOrderId).orElse(null);
        var bulkMaterial = bulkMaterialRepository.findById(bulkMaterialId).orElse(null);
        if (bulkOrder == null || bulkMaterial == null) {
            return BigDecimal.ZERO;
        }
        var consumption = bulkMaterial.getConsumption();
        if (consumption == null || consumption.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        var productionQty = bulkOrder.getTotalQuantity();
        if (productionQty == null || productionQty <= 0) {
            return BigDecimal.ZERO;
        }
        return consumption.multiply(BigDecimal.valueOf(productionQty));
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialReturn removeItem(Long returnSlipId, Long itemId) {
        var returnSlip = factoryMaterialReturnRepository.require(returnSlipId);
        returnSlip.removeItem(itemId);
        return factoryMaterialReturnRepository.save(returnSlip);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialReturn updateItems(Long returnSlipId, List<FactoryMaterialReturnItemDto> itemDtos) {
        var returnSlip = factoryMaterialReturnRepository.require(returnSlipId);
        updateItems(returnSlip, itemDtos);
        return factoryMaterialReturnRepository.save(returnSlip);
    }

    public void updateItems(FactoryMaterialReturn returnSlip, List<FactoryMaterialReturnItemDto> itemDtos) {
        AssertionUtils.must(returnSlip.getStatus() == FactoryMaterialReturnStatus.DRAFT || returnSlip.getStatus() == FactoryMaterialReturnStatus.REVOKED, "工厂核料单状态无效");
        if (CollectionUtils.isEmpty(itemDtos)) {
            return;
        }
        for (var itemDto : itemDtos) {
            if (itemDto.getId() == null) {
                continue;
            }
            returnSlip.getItems().stream()
                .filter(item -> Objects.equals(item.getId(), itemDto.getId()))
                .findFirst()
                .ifPresent(item -> {
                    if (itemDto.getActualStockQty() != null) {
                        item.setActualStockQty(itemDto.getActualStockQty());
                    }
                });
        }
    }
}
