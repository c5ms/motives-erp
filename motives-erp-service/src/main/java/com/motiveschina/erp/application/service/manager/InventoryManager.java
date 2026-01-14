package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.inventory.*;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.production.FactoryMaterialReceipt;
import com.motiveschina.erp.domain.production.FactoryMaterialReceiptItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryManager {

    private final InventoryRepository inventoryRepository;
    private final MaterialScheduleRepository materialScheduleRepository;

    public void createFor(FactoryMaterialReceipt factoryMaterialReceipt) {
        if (factoryMaterialReceipt == null || CollectionUtils.isEmpty(factoryMaterialReceipt.getItems())) {
            return;
        }
        var inventories = new ArrayList<Inventory>();

        for (FactoryMaterialReceiptItem item : factoryMaterialReceipt.getItems()) {
            var schedule = materialScheduleRepository.findById(item.getScheduleId())
                .orElse(null);

            if (schedule == null) {
                continue;
            }

            var unitPrice = schedule.getUnitPrice() != null ? schedule.getUnitPrice() : BigDecimal.ZERO;
            var receiveQty = item.getReceiveQty() != null ? item.getReceiveQty() : BigDecimal.ZERO;

            if (receiveQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            var sku = InventorySku.materialForBulkOrder(item.getMaterial(), unitPrice ,InventoryType.GARMENT);
            var location = InventoryLocation.factory(factoryMaterialReceipt.getFactory());
            var qty = InventoryQty.pending(receiveQty);
            var inventory = Inventory.pending(sku, location, qty);

            inventories.add(inventory);
        }

        if (CollectionUtils.isNotEmpty(inventories)) {
            inventoryRepository.saveAll(inventories);
        }
    }

}

