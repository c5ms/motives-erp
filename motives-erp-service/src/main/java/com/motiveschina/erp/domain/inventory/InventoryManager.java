package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.purchase.PurchaseItem;
import com.motiveschina.erp.domain.purchase.PurchaseOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Component
public class InventoryManager {
    public List<Inventory> createInventoryForPurchaseOrder(PurchaseOrder order) {
        return order.getItems().stream()
            .map(this::toInventory)
            .toList();

    }

    private Inventory toInventory(PurchaseItem item) {
        return Inventory.pending(
            InventoryUnit.materialForBulkOrder(
                item.getMaterialId(),
                item.getUnitPrice(),
                item.getBulkOrderId(),
                item.getSupplierId(),
                item.getPurchaseOrder().getId()),

            InventoryLocation.supplier(item.getSupplierId()),

            InventoryQty.pending(item.getQuantity()),

            -1L
        );
    }
}
