package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.production.material.ProductionStockOrder;
import com.motiveschina.erp.domain.production.material.ProductionStockOrderRemainder;
import com.motiveschina.erp.domain.production.material.ProductionStockOrderItem;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 核料明细重建器，仅依赖 Repository，供 Manager 与 Service 共用。
 * 根据核料排产重建核料明细，理论消耗优先使用出运数量（remainder.shipmentQty），无则用排产数量。
 */
@Component
@RequiredArgsConstructor
public class ProductionStockOrderItemRebuilder {

    private final InventoryRepository inventoryRepository;
    private final MaterialRequestRepository materialRequestRepository;

    /**
     * 根据核料排产重建核料明细（理论消耗优先使用出运数量，无则用排产数量）
     */
    public void rebuildItems(ProductionStockOrder order) {
        var existingByInventoryId = CollectionUtils.emptyIfNull(order.getItems()).stream()
            .filter(i -> i.getInventoryId() != null)
            .collect(Collectors.toMap(ProductionStockOrderItem::getInventoryId, i -> i, (a, b) -> a));

        var schedules = CollectionUtils.emptyIfNull(order.getRemainders()).stream()
            .map(ProductionStockOrderRemainder::getProductionSchedule)
            .filter(Objects::nonNull)
            .toList();
        if (schedules.isEmpty()) {
            order.resetItems(Collections.emptyList());
            return;
        }

        // 批量获取库存
        var inventories = schedules.stream()
            .flatMap(schedule ->
                inventoryRepository.findBulkMaterial(schedule.getBulkOrderId(), order.getFactory().getId(), InventoryStatus.NORMAL).stream())
            .filter(inv -> inv != null && inv.getId() != null && inv.getUnit() != null && inv.getUnit().getMaterial() != null)
            .toList();

        if (inventories.isEmpty()) {
            order.resetItems(Collections.emptyList());
            return;
        }

        var itemMap = new HashMap<Long, ProductionStockOrderItem>();
        for (var inv : inventories) {
            var existed = existingByInventoryId.get(inv.getId());
            if (existed != null) {
                existed.updateReceiveQty(inv.getQuantity().getTotalQty());
                itemMap.put(inv.getId(), existed);
            } else {
                itemMap.put(inv.getId(), ProductionStockOrderItem.create(order, inv));
            }
        }

        var items = itemMap.values().stream()
            .sorted(Comparator.comparing(ProductionStockOrderItem::getInventoryId))
            .toList();

        // 计算每个物料的总消耗量
        var totalConsumeByMaterialId = calculateTotalConsumptionByMaterial(order);

        // 按物料分组分配消耗量
        var itemsByMaterialId = items.stream()
            .collect(Collectors.groupingBy(i -> i.getMaterial().getId()));

        for (var entry : itemsByMaterialId.entrySet()) {
            var materialId = entry.getKey();
            var materialItems = entry.getValue().stream()
                .sorted(Comparator.comparing(ProductionStockOrderItem::getInventoryId))
                .toList();
            var remainingConsume = totalConsumeByMaterialId.getOrDefault(materialId, BigDecimal.ZERO);
            allocateConsumptionToItems(materialItems, remainingConsume);
        }

        order.resetItems(items);
    }

    /**
     * 计算每个物料的总消耗量
     */
    private Map<Long, BigDecimal> calculateTotalConsumptionByMaterial(ProductionStockOrder order) {
        var totalConsumeByMaterialId = new HashMap<Long, BigDecimal>();
        var remainders = CollectionUtils.emptyIfNull(order.getRemainders());
        for (var remainder : remainders) {
            var schedule = remainder.getProductionSchedule();
            if (schedule == null) {
                continue;
            }

            var qty = BigDecimal.valueOf(
                Optional.ofNullable(remainder.getShipmentQty())
                    .orElse(Optional.ofNullable(schedule.getQuantity()).orElse(0))
            );

            var plans = materialRequestRepository.findByBulkOrderId(schedule.getBulkOrderId());
            if (CollectionUtils.isEmpty(plans)) {
                continue;
            }
            for (MaterialRequest plan : plans) {
                var materialId = Optional.ofNullable(plan.getMaterial())
                    .map(AbstractDomainRoot::getId)
                    .orElse(null);

                if (materialId == null) {
                    continue;
                }

                var consumption = Optional.ofNullable(plan.getItems())
                    .filter(items -> !items.isEmpty())
                    .map(items -> items.get(0).getMaterialConsumption())
                    .orElse(BigDecimal.ZERO);

                var consume = qty.multiply(consumption);
                totalConsumeByMaterialId.merge(materialId, consume, BigDecimal::add);
            }
        }

        return totalConsumeByMaterialId;
    }

    /**
     * 将消耗量分配到指定物料的所有项目上
     */
    private void allocateConsumptionToItems(List<ProductionStockOrderItem> materialItems, BigDecimal totalConsume) {
        var remainingConsume = totalConsume;

        for (var item : materialItems) {
            var receiveQty = Optional.ofNullable(item.getReceiveQty()).orElse(BigDecimal.ZERO);
            var consumeQty = remainingConsume.compareTo(BigDecimal.ZERO) > 0
                ? (receiveQty.compareTo(remainingConsume) <= 0 ? receiveQty : remainingConsume)
                : BigDecimal.ZERO;

            item.updateConsumeQty(consumeQty);
            remainingConsume = remainingConsume.subtract(consumeQty);
        }
    }
}
