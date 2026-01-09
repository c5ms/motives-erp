package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.InventoryQuery;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.inventory.InventoryFilter;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public Page<Inventory> query(InventoryQuery query, Pageable pageable) {
        var filter = InventoryFilter.builder()
            .status(query.getStatus())
            .type(query.getType())
            .materialId(query.getMaterialId())
            .styleId(query.getStyleId())
            .bulkOrderId(query.getBulkOrderId())
            .purchaseOrderId(query.getPurchaseOrderId())
            .supplierId(query.getSupplierId())
            .departmentId(query.getDepartmentId())
            .factoryId(query.getFactoryId())
            .warehouseId(query.getWarehouseId())
            .empty(query.getEmpty())
            .shared(query.getShared())
            .locked(query.getLocked())
            .build();
        return inventoryRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<Inventory> list(InventoryQuery query, Sort sort) {
        var filter = InventoryFilter.builder()
            .status(query.getStatus())
            .type(query.getType())
            .materialId(query.getMaterialId())
            .styleId(query.getStyleId())
            .bulkOrderId(query.getBulkOrderId())
            .purchaseOrderId(query.getPurchaseOrderId())
            .supplierId(query.getSupplierId())
            .departmentId(query.getDepartmentId())
            .factoryId(query.getFactoryId())
            .warehouseId(query.getWarehouseId())
            .empty(query.getEmpty())
            .shared(query.getShared())
            .locked(query.getLocked())
            .build();
        return inventoryRepository.query(filter, sort);
    }
}

