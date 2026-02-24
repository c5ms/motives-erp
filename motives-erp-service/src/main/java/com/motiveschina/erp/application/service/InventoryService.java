package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.InventoryConverter;
import com.motiveschina.erp.application.converter.InventoryLogConverter;
import com.motiveschina.erp.application.model.dto.InventoryDto;
import com.motiveschina.erp.application.model.dto.InventoryLogDto;
import com.motiveschina.erp.application.model.query.InventoryQuery;
import com.motiveschina.erp.domain.inventory.*;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.inventory.InventoryLogRepository;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryUnitType;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryLogRepository inventoryLogRepository;
    private final InventoryConverter inventoryConverter;
    private final InventoryLogConverter inventoryLogConverter;

    @Transactional(readOnly = true)
    public InventoryDto getById(Long id) {
        return inventoryConverter.toDto(inventoryRepository.require(id));
    }

    @Transactional(readOnly = true)
    public List<InventoryLogDto> listLogs(Long inventoryId) {
        return inventoryLogRepository.findByInventory_IdOrderByIdAsc(inventoryId).stream()
            .map(inventoryLogConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<InventoryDto> queryMaterial(InventoryQuery query, Pageable pageable) {
        var page = inventoryRepository.findAll(buildInventorySpec(query, InventoryUnitType.MATERIAL, query.getEmpty(), query.getLocked()), pageable);
        return page.map(inventoryConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<InventoryDto> queryInventoryMaterial(InventoryQuery query, Pageable pageable) {
        List<Long> excludeIds;
        if (StringUtils.isNotBlank(query.getExcludeInventoryIds())) {
            excludeIds = Arrays.stream(query.getExcludeInventoryIds().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());
        } else {
            excludeIds = new ArrayList<>();
        }
        var spec = Specifications.query(Inventory.class)
            .and(CollectionUtils.isNotEmpty(excludeIds), (root, q,b) -> b.not(root.get("id").in(excludeIds)))
            .and(Objects.nonNull(query.getStatus()), (root, q,b) -> b.equal(root.get("status"), query.getStatus()))
            .and(Objects.nonNull(query.getSource()), (root, q,b) -> b.equal(root.get("ctx").get("source"), query.getSource()))
            .and(Objects.nonNull(query.getType()), (root, q,b) -> b.equal(root.get("unit").get("type"), query.getType()))
            .and(Objects.nonNull(query.getMaterialId()), (root, q,b) -> b.equal(root.get("unit").get("material").get("id"), query.getMaterialId()))
            .and(Objects.nonNull(query.getSupplierId()), (root, q,b) -> b.equal(root.get("unit").get("supplier").get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getFactoryId()), (root, q,b) -> b.equal(root.get("location").get("factory").get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getEmpty()), (root, q,b) -> b.equal(root.get("empty"), false))
            .and(Objects.nonNull(query.getShared()), (root, q,b) -> b.equal(root.get("shared"), query.getShared()))
            .and(Objects.nonNull(query.getLocked()), (root, q,b) -> b.equal(root.get("locked"), false))
            .and(StringUtils.isNotBlank(query.getMaterialName()),
                (root, q,b) -> b.like(
                    b.lower(root.get("unit").get("material").get("invoiceName")),
                    "%" + query.getMaterialName().toLowerCase() + "%"
                ))
            .and(StringUtils.isNotBlank(query.getStyleNo()),
                (root, q,b) -> b.like(
                    b.lower(root.get("ctx").get("styleNo")),
                    "%" + query.getStyleNo().toLowerCase() + "%"
                ))
            .getSpec();
        var page =  inventoryRepository.findAll(spec, pageable);
        return page.map(inventoryConverter::toDto);
    }


    @Transactional(readOnly = true)
    public Page<InventoryDto> queryGarment(InventoryQuery query, Pageable pageable) {
        var page = inventoryRepository.findAll(buildGarmentSpec(query, query.getEmpty(), query.getLocked()), pageable);
        return page.map(inventoryConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<InventoryDto> listGarment(InventoryQuery query, Sort sort) {
        return inventoryRepository.findAll(buildGarmentSpec(query, query.getEmpty(), query.getLocked()), sort).stream()
            .map(inventoryConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<InventoryDto> querySampleGarment(InventoryQuery query, Pageable pageable) {
        var page = inventoryRepository.findAll(buildInventorySpec(query, InventoryUnitType.SAMPLE_GARMENT, query.getEmpty(), query.getLocked()), pageable);
        return page.map(inventoryConverter::toDto);
    }

    private org.springframework.data.jpa.domain.Specification<Inventory> buildGarmentSpec(InventoryQuery query, Boolean empty, Boolean locked) {
        var unitTypes = Set.of(InventoryUnitType.GARMENT, InventoryUnitType.SAMPLE_GARMENT);
        return Specifications.query(Inventory.class)
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .and(Objects.nonNull(query.getSource()), (root, q, b) -> b.equal(root.get("ctx").get("source"), query.getSource()))
            .and((root, q, b) -> root.get("unit").get("type").in(unitTypes))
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

    private Specification<Inventory> buildInventorySpec(InventoryQuery query, InventoryUnitType type, Boolean empty, Boolean locked) {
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

    @Transactional(rollbackFor = Exception.class)
    public InventoryDto setLocked(Long id, boolean locked) {
        var inventory = inventoryRepository.require(id);
        inventory.applyLocked(locked);
        inventoryRepository.save(inventory);
        return inventoryConverter.toDto(inventory);
    }

    @Transactional(rollbackFor = Exception.class)
    public InventoryDto setShared(Long id, boolean shared) {
        var inventory = inventoryRepository.require(id);
        inventory.applyShared(shared);
        inventoryRepository.save(inventory);
        return inventoryConverter.toDto(inventory);
    }
}

