package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryStatus;
import com.motiveschina.erp.domain.inventory.InventoryType;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainder;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainderItem;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainderRepository;
import com.motiveschina.erp.domain.production.plan.ProductionSchedule;
import com.motiveschina.erp.domain.purchase.plan.MaterialPlan;
import com.motiveschina.erp.domain.purchase.plan.MaterialPlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class FactoryMaterialRemainderManager {

    private final FactoryMaterialRemainderRepository factoryMaterialRemainderRepository;
    private final InventoryRepository inventoryRepository;
    private final MaterialPlanRepository materialPlanRepository;

    public void createFor(ProductionSchedule schedule) {
        var factory = schedule.getFactory();
        var bulkOrderId = schedule.getBulkOrderId();

        var inventories = inventoryRepository.findBulkMaterial(bulkOrderId, factory.getId(), InventoryStatus.NORMAL);

        if (inventories == null || inventories.isEmpty()) {
            var existingRemainders = factoryMaterialRemainderRepository.findByProductionScheduleId(schedule.getId());
            for (FactoryMaterialRemainder existingRemainder : existingRemainders) {
                removeInvalidRemainder(existingRemainder);
            }
            return;
        }

        var validInventories = inventories.stream()
            .filter(inventory -> inventory.getCtx() != null && inventory.getCtx().getType() == InventoryType.BULK_MATERIAL)
            .filter(inventory -> inventory.getUnit() != null && inventory.getUnit().getMaterial() != null)
            .toList();

        if (validInventories.isEmpty()) {
            var existingRemainders = factoryMaterialRemainderRepository.findByProductionScheduleId(schedule.getId());
            for (FactoryMaterialRemainder existingRemainder : existingRemainders) {
                removeInvalidRemainder(existingRemainder);
            }
            return;
        }

        var existingRemainders = factoryMaterialRemainderRepository.findByProductionScheduleId(schedule.getId());
        var itemGroup = validInventories.stream()
            .collect(Collectors.groupingBy(inventory -> {
                var materialId = inventory.getUnit().getMaterial().getId();
                return new FactoryMaterialRemainderItem.GroupKey(materialId);
            }));
        var invalidRemainders = new HashSet<>(existingRemainders);

        for (var entry : itemGroup.entrySet()) {
            var groupKey = entry.getKey();
            var inventoryList = entry.getValue();
            var firstInventory = inventoryList.get(0);
            var material = firstInventory.getUnit().getMaterial();

            var remainder = existingRemainders.stream()
                .filter(er -> hasSameGroupKey(er, groupKey))
                .findFirst()
                .orElseGet(() -> FactoryMaterialRemainder.create(factory, schedule, material));

            var items = inventoryList.stream()
                .map(inventory -> FactoryMaterialRemainderItem.create(remainder, inventory))
                .toList();

            remainder.setItems(items);
            var materialConsumption = getMaterialConsumption(schedule.getBulkOrderId(), material.getId());
            remainder.calculateConsumeAndRemainQty(materialConsumption);
            factoryMaterialRemainderRepository.save(remainder);
            invalidRemainders.remove(remainder);
        }

        for (FactoryMaterialRemainder remainder : invalidRemainders) {
            removeInvalidRemainder(remainder);
        }
    }


    private boolean hasSameGroupKey(FactoryMaterialRemainder remainder, FactoryMaterialRemainderItem.GroupKey groupKey) {
        if (remainder.getItems() == null || remainder.getItems().isEmpty()) {
            return false;
        }
        var firstItem = remainder.getItems().get(0);
        var remainderGroupKey = firstItem.buildGroupKey();
        return Objects.equals(remainderGroupKey.getValue(), groupKey.getValue());
    }

    private void removeInvalidRemainder(FactoryMaterialRemainder remainder) {
        if (remainder.isNew()) {
            return;
        }
        factoryMaterialRemainderRepository.delete(remainder);
    }

    private BigDecimal getMaterialConsumption(Long bulkOrderId, Long materialId) {
        if (bulkOrderId == null || materialId == null) {
            return BigDecimal.ZERO;
        }
        var materialPlans = materialPlanRepository.findByBulkOrderId(bulkOrderId);
        if (materialPlans == null || materialPlans.isEmpty()) {
            return BigDecimal.ZERO;
        }
        for (MaterialPlan plan : materialPlans) {
            if (plan.getMaterial() != null && Objects.equals(plan.getMaterial().getId(), materialId)) {
                var items = plan.getItems();
                if (items != null && !items.isEmpty()) {
                    var firstItem = items.get(0);
                    if (firstItem.getMaterialConsumption() != null) {
                        return firstItem.getMaterialConsumption();
                    }
                }
            }
        }
        return BigDecimal.ZERO;
    }
}
