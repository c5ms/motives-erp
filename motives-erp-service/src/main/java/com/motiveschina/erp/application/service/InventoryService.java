package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.InventoryQuery;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.inventory.InventoryFilter;
import com.motiveschina.erp.domain.inventory.InventoryLog;
import com.motiveschina.erp.domain.inventory.InventoryLogRepository;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryUnitType;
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
    private final InventoryLogRepository inventoryLogRepository;

    @Transactional(readOnly = true)
    public Inventory getById(Long id) {
        return inventoryRepository.require(id);
    }

    @Transactional(readOnly = true)
    public List<InventoryLog> listLogs(Long inventoryId) {
        return inventoryLogRepository.findByInventory_IdOrderByIdAsc(inventoryId);
    }

    @Transactional(readOnly = true)
    public Page<Inventory> queryMaterial(InventoryQuery query, Pageable pageable) {
        var filter = InventoryFilter.builder()
            .status(query.getStatus())
            .source(query.getSource())
            .type(InventoryUnitType.MATERIAL)
            .materialId(query.getMaterialId())
            .supplierId(query.getSupplierId())
            .factoryId(query.getFactoryId())
            .empty(query.getEmpty())
            .shared(query.getShared())
            .locked(query.getLocked())
            .materialName(query.getMaterialName())
            .styleNo(query.getStyleNo())
            .build();
        return inventoryRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<Inventory> listMaterial(InventoryQuery query, Sort sort) {
        var filter = InventoryFilter.builder()
            .status(query.getStatus())
            .source(query.getSource())
            .type(InventoryUnitType.MATERIAL)
            .materialId(query.getMaterialId())
            .supplierId(query.getSupplierId())
            .factoryId(query.getFactoryId())
            .empty(query.getEmpty())
            .shared(query.getShared())
            .locked(query.getLocked())
            .materialName(query.getMaterialName())
            .styleNo(query.getStyleNo())
            .build();
        return inventoryRepository.query(filter, sort);
    }

    @Transactional(readOnly = true)
    public Page<Inventory> queryTransferMaterial(InventoryQuery query, Pageable pageable) {
        var filter = InventoryFilter.builder()
            .status(query.getStatus())
            .source(query.getSource())
            .type(InventoryUnitType.MATERIAL)
            .materialId(query.getMaterialId())
            .supplierId(query.getSupplierId())
            .factoryId(query.getFactoryId())
            .empty(false)
            .shared(query.getShared())
            .locked(false)
            .materialName(query.getMaterialName())
            .styleNo(query.getStyleNo())
            .build();
        return inventoryRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Inventory> queryGarment(InventoryQuery query, Pageable pageable) {
        var filter = InventoryFilter.builder()
            .status(query.getStatus())
            .source(query.getSource())
            .type(InventoryUnitType.GARMENT)
            .materialId(query.getMaterialId())
            .supplierId(query.getSupplierId())
            .factoryId(query.getFactoryId())
            .empty(query.getEmpty())
            .shared(query.getShared())
            .locked(query.getLocked())
            .materialName(query.getMaterialName())
            .styleNo(query.getStyleNo())
            .build();
        return inventoryRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<Inventory> listGarment(InventoryQuery query, Sort sort) {
        var filter = InventoryFilter.builder()
            .status(query.getStatus())
            .source(query.getSource())
            .type(InventoryUnitType.GARMENT)
            .materialId(query.getMaterialId())
            .supplierId(query.getSupplierId())
            .factoryId(query.getFactoryId())
            .empty(query.getEmpty())
            .shared(query.getShared())
            .locked(query.getLocked())
            .materialName(query.getMaterialName())
            .styleNo(query.getStyleNo())
            .build();
        return inventoryRepository.query(filter, sort);
    }
}

