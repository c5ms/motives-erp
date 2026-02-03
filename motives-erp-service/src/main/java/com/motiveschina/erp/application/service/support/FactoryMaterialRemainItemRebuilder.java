package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemain;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainder;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainderItem;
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
public class FactoryMaterialRemainItemRebuilder {

    private final InventoryRepository inventoryRepository;
    private final MaterialRequestRepository materialRequestRepository;

    /**
     * 根据核料排产重建核料明细（理论消耗优先使用出运数量，无则用排产数量）
     */
    public void rebuildItems(FactoryMaterialRemain remain) {
        var existingByInventoryId = CollectionUtils.emptyIfNull(remain.getItems()).stream()
            .filter(i -> i.getInventoryId() != null)
            .collect(Collectors.toMap(FactoryMaterialRemainderItem::getInventoryId, i -> i, (a, b) -> a));

        var schedules = CollectionUtils.emptyIfNull(remain.getRemainders()).stream()
            .map(FactoryMaterialRemainder::getProductionSchedule)
            .filter(Objects::nonNull)
            .toList();
        if (schedules.isEmpty()) {
            remain.resetItems(Collections.emptyList());
            return;
        }

        var inventories = new ArrayList<Inventory>();
        for (var schedule : schedules) {
            inventories.addAll(inventoryRepository.findBulkMaterial(schedule.getBulkOrderId(), remain.getFactory().getId(), InventoryStatus.NORMAL));
        }
        if (inventories.isEmpty()) {
            remain.resetItems(Collections.emptyList());
            return;
        }

        var itemMap = new HashMap<Long, FactoryMaterialRemainderItem>();
        for (var inv : inventories) {
            if (inv == null || inv.getId() == null || inv.getUnit() == null || inv.getUnit().getMaterial() == null) {
                continue;
            }
            var existed = existingByInventoryId.get(inv.getId());
            if (existed != null) {
                existed.updateReceiveQty(inv.getQuantity().getTotalQty());
                itemMap.put(inv.getId(), existed);
                continue;
            }
            itemMap.put(inv.getId(), FactoryMaterialRemainderItem.create(remain, inv));
        }

        var items = itemMap.values().stream().sorted(Comparator.comparing(FactoryMaterialRemainderItem::getInventoryId)).toList();

        // 理论消耗：以出运明细为主时用 remainder.shipmentQty，否则用排产数量
        var totalConsumeByMaterialId = new HashMap<Long, BigDecimal>();
        var remainders = CollectionUtils.emptyIfNull(remain.getRemainders());
        for (var remainder : remainders) {
            var schedule = remainder.getProductionSchedule();
            if (schedule == null) {
                continue;
            }
            int qtyInt = remainder.getShipmentQty() != null
                ? remainder.getShipmentQty()
                : (schedule.getQuantity() != null ? schedule.getQuantity() : 0);
            var qty = BigDecimal.valueOf(qtyInt);
            var plans = materialRequestRepository.findByBulkOrderId(schedule.getBulkOrderId());
            if (plans == null || plans.isEmpty()) {
                continue;
            }
            for (MaterialRequest plan : plans) {
                if (plan.getMaterial() == null || plan.getMaterial().getId() == null) {
                    continue;
                }
                var materialId = plan.getMaterial().getId();
                var consumption = plan.getItems() != null && !plan.getItems().isEmpty() && plan.getItems().get(0).getMaterialConsumption() != null
                    ? plan.getItems().get(0).getMaterialConsumption()
                    : BigDecimal.ZERO;
                var consume = qty.multiply(consumption);
                totalConsumeByMaterialId.merge(materialId, consume, BigDecimal::add);
            }
        }

        var itemsByMaterialId = items.stream().collect(Collectors.groupingBy(i -> i.getMaterial().getId()));
        for (var entry : itemsByMaterialId.entrySet()) {
            var materialId = entry.getKey();
            var materialItems = entry.getValue().stream().sorted(Comparator.comparing(FactoryMaterialRemainderItem::getInventoryId)).toList();
            var remainingConsume = totalConsumeByMaterialId.getOrDefault(materialId, BigDecimal.ZERO);
            for (var item : materialItems) {
                var receiveQty = item.getReceiveQty() != null ? item.getReceiveQty() : BigDecimal.ZERO;
                var consumeQty = remainingConsume.compareTo(BigDecimal.ZERO) > 0
                    ? (receiveQty.compareTo(remainingConsume) <= 0 ? receiveQty : remainingConsume)
                    : BigDecimal.ZERO;
                item.updateConsumeQty(consumeQty);
                remainingConsume = remainingConsume.subtract(consumeQty);
            }
        }

        remain.resetItems(items);
    }
}
