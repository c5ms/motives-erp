package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.WarehouseConverter;
import com.motiveschina.erp.application.model.dto.WarehouseDto;
import com.motiveschina.erp.application.model.query.WarehouseQuery;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import com.motiveschina.erp.domain.sys.warehouse.Warehouse;
import com.motiveschina.erp.domain.sys.warehouse.WarehouseRepository;
import com.motiveschina.erp.domain.sys.warehouse.WarehouseType;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final FactoryRepository factoryRepository;
    private final ForwarderRepository forwarderRepository;
    private final WarehouseConverter warehouseConverter;

    @Transactional(rollbackFor = Exception.class)
    public WarehouseDto save(WarehouseDto dto) {
        var warehouse = Optional.ofNullable(dto.getId())
            .map(warehouseRepository::require)
            .orElseGet(Warehouse::new);

        AssertionUtils.must(warehouseRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), "仓库名称已存在");
        AssertionUtils.must(warehouseRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), "仓库简称已存在");

        warehouse.setName(dto.getName());
        warehouse.setNameEn(dto.getNameEn());
        warehouse.setShortName(dto.getShortName());
        warehouse.setAddress(dto.getAddress());
        warehouse.setAddressEn(dto.getAddressEn());
        warehouse.setContactName(dto.getContactName());
        warehouse.setContactPhone(dto.getContactPhone());
        warehouse.setRemark(dto.getRemark());
        warehouse.setType(dto.getType());

        if (dto.getType() == WarehouseType.FACTORY) {
            AssertionUtils.must(dto.getFactoryId() != null, "工厂类型仓库必须关联工厂");
            warehouse.setFactory(factoryRepository.require(dto.getFactoryId()));
            warehouse.setForwarder(null);
        } else if (dto.getType() == WarehouseType.FORWARDER) {
            AssertionUtils.must(dto.getForwarderId() != null, "货代类型仓库必须关联货代");
            warehouse.setForwarder(forwarderRepository.require(dto.getForwarderId()));
            warehouse.setFactory(null);
        } else {
            warehouse.setFactory(null);
            warehouse.setForwarder(null);
        }

        if (warehouse.isNew()) {
            warehouse.setStatus(PartnerStatus.DRAFT);
        }

        warehouseRepository.save(warehouse);
        return warehouseConverter.toDto(warehouse);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var warehouse = warehouseRepository.require(id);
        AssertionUtils.must(warehouse.getStatus() == PartnerStatus.DRAFT, "只有草稿状态可删除");
        warehouseRepository.delete(warehouse);
    }

    @Transactional(rollbackFor = Exception.class)
    public WarehouseDto enable(Long id) {
        var warehouse = warehouseRepository.require(id);
        warehouse.enable();
        warehouseRepository.save(warehouse);
        return warehouseConverter.toDto(warehouse);
    }

    @Transactional(rollbackFor = Exception.class)
    public WarehouseDto disable(Long id) {
        var warehouse = warehouseRepository.require(id);
        warehouse.disable();
        warehouseRepository.save(warehouse);
        return warehouseConverter.toDto(warehouse);
    }

    @Transactional(rollbackFor = Exception.class)
    public WarehouseDto submit(Long id) {
        var warehouse = warehouseRepository.require(id);
        warehouse.submit();
        warehouseRepository.save(warehouse);
        return warehouseConverter.toDto(warehouse);
    }

    @Transactional(readOnly = true)
    public Optional<WarehouseDto> getById(Long id) {
        return warehouseRepository.findById(id).map(warehouseConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<WarehouseDto> query(WarehouseQuery query, Pageable pageable) {
        return warehouseRepository.findAll(buildWarehouseSpec(query), pageable).map(warehouseConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<WarehouseDto> list(WarehouseQuery query, Sort sort) {
        return warehouseRepository.findAll(buildWarehouseSpec(query), sort).stream()
            .map(warehouseConverter::toDto)
            .toList();
    }

    private org.springframework.data.jpa.domain.Specification<Warehouse> buildWarehouseSpec(WarehouseQuery query) {
        return Specifications.query(Warehouse.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get(Warehouse.Fields.name), "%" + query.getName() + "%"))
            .and(StringUtils.isNotBlank(query.getShortName()), (root, q, b) -> b.like(root.get(Warehouse.Fields.shortName), "%" + query.getShortName() + "%"))
            .and(Objects.nonNull(query.getType()), (root, q, b) -> b.equal(root.get(Warehouse.Fields.type), query.getType()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(Warehouse.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> b.equal(root.get("factory").get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getForwarderId()), (root, q, b) -> b.equal(root.get("forwarder").get("id"), query.getForwarderId()))
            .getSpec();
    }
}
