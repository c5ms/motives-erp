package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.InventoryQuery;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.inventory.InventoryLog;
import com.motiveschina.erp.domain.inventory.InventoryLogRepository;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryUnitType;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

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
        return inventoryRepository.findAll(buildInventorySpec(query, InventoryUnitType.MATERIAL, query.getEmpty(), query.getLocked()), pageable);
    }

    @Transactional(readOnly = true)
    public List<Inventory> listMaterial(InventoryQuery query, Sort sort) {
        return inventoryRepository.findAll(buildInventorySpec(query, InventoryUnitType.MATERIAL, query.getEmpty(), query.getLocked()), sort);
    }

    @Transactional(readOnly = true)
    public Page<Inventory> queryTransferMaterial(InventoryQuery query, Pageable pageable) {
        return inventoryRepository.findAll(buildInventorySpec(query, InventoryUnitType.MATERIAL, false, false), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Inventory> queryGarment(InventoryQuery query, Pageable pageable) {
        return inventoryRepository.findAll(buildInventorySpec(query, InventoryUnitType.GARMENT, query.getEmpty(), query.getLocked()), pageable);
    }

    @Transactional(readOnly = true)
    public List<Inventory> listGarment(InventoryQuery query, Sort sort) {
        return inventoryRepository.findAll(buildInventorySpec(query, InventoryUnitType.GARMENT, query.getEmpty(), query.getLocked()), sort);
    }

    private org.springframework.data.jpa.domain.Specification<Inventory> buildInventorySpec(InventoryQuery query, InventoryUnitType type, Boolean empty, Boolean locked) {
        return Specifications.query(Inventory.class)
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .and(Objects.nonNull(query.getSource()), (root, q, b) -> b.equal(root.get("ctx").get("source"), query.getSource()))
            .and((root, q, b) -> b.equal(root.get("unit").get("type"), type))
            .and(Objects.nonNull(query.getMaterialId()), (root, q, b) -> b.equal(root.get("unit").get("material").get("id"), query.getMaterialId()))
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> b.equal(root.get("unit").get("supplier").get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> b.equal(root.get("location").get("factory").get("id"), query.getFactoryId()))
            .and(Objects.nonNull(empty), (root, q, b) -> b.equal(root.get("empty"), empty))
            .and(Objects.nonNull(query.getShared()), (root, q, b) -> b.equal(root.get("shared"), query.getShared()))
            .and(Objects.nonNull(locked), (root, q, b) -> b.equal(root.get("locked"), locked))
            .and(StringUtils.isNotBlank(query.getMaterialName()), (root, q, b) -> b.like(b.lower(root.get("unit").get("material").get("invoiceName")), "%" + query.getMaterialName().toLowerCase() + "%"))
            .and(StringUtils.isNotBlank(query.getStyleNo()), (root, q, b) -> b.like(b.lower(root.get("ctx").get("styleNo")), "%" + query.getStyleNo().toLowerCase() + "%"))
            .getSpec();
    }
}

