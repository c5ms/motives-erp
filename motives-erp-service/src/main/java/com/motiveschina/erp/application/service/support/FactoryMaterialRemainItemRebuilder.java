package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemain;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainder;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainderItem;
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

        // 批量获取库存
        var inventories = schedules.stream()
            .flatMap(schedule ->
                inventoryRepository.findBulkMaterial(schedule.getBulkOrderId(), remain.getFactory().getId(), InventoryStatus.NORMAL).stream())
            .filter(inv -> inv != null && inv.getId() != null && inv.getUnit() != null && inv.getUnit().getMaterial() != null)
            .toList();

        if (inventories.isEmpty()) {
            remain.resetItems(Collections.emptyList());
            return;
        }

        var itemMap = new HashMap<Long, FactoryMaterialRemainderItem>();
        for (var inv : inventories) {
            var existed = existingByInventoryId.get(inv.getId());
            if (existed != null) {
                existed.updateReceiveQty(inv.getQuantity().getTotalQty());
                itemMap.put(inv.getId(), existed);
            } else {
                itemMap.put(inv.getId(), FactoryMaterialRemainderItem.create(remain, inv));
            }
        }

        var items = itemMap.values().stream()
            .sorted(Comparator.comparing(FactoryMaterialRemainderItem::getInventoryId))
            .toList();

        // 计算每个物料的总消耗量
        var totalConsumeByMaterialId = calculateTotalConsumptionByMaterial(remain);

        // 按物料分组分配消耗量
        var itemsByMaterialId = items.stream()
            .collect(Collectors.groupingBy(i -> i.getMaterial().getId()));

        for (var entry : itemsByMaterialId.entrySet()) {
            var materialId = entry.getKey();
            var materialItems = entry.getValue().stream()
                .sorted(Comparator.comparing(FactoryMaterialRemainderItem::getInventoryId))
                .toList();
            var remainingConsume = totalConsumeByMaterialId.getOrDefault(materialId, BigDecimal.ZERO);
            allocateConsumptionToItems(materialItems, remainingConsume);
        }

        remain.resetItems(items);
    }

    /**
     * 计算每个物料的总消耗量
     */
    private Map<Long, BigDecimal> calculateTotalConsumptionByMaterial(FactoryMaterialRemain remain) {
        var totalConsumeByMaterialId = new HashMap<Long, BigDecimal>();
        var remainders = CollectionUtils.emptyIfNull(remain.getRemainders());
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
    private void allocateConsumptionToItems(List<FactoryMaterialRemainderItem> materialItems, BigDecimal totalConsume) {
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
