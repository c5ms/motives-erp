package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.WarehouseDto;
import com.motiveschina.erp.application.model.query.WarehouseQuery;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.common.partner.ForwarderRepository;
import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.domain.common.warehouse.Warehouse;
import com.motiveschina.erp.domain.common.warehouse.WarehouseFilter;
import com.motiveschina.erp.domain.common.warehouse.WarehouseRepository;
import com.motiveschina.erp.domain.common.warehouse.WarehouseType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final FactoryRepository factoryRepository;
    private final ForwarderRepository forwarderRepository;

    @Transactional(rollbackFor = Exception.class)
    public Warehouse save(WarehouseDto dto) {
        var warehouse = Optional.ofNullable(dto.getId())
            .map(warehouseRepository::require)
            .orElseGet(Warehouse::new);

        AssertionUtils.must(warehouseRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), Warehouse.DUPLICATED_WAREHOUSE_NAME);
        AssertionUtils.must(warehouseRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), Warehouse.DUPLICATED_WAREHOUSE_SHORT_NAME);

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
        return warehouse;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var warehouse = warehouseRepository.require(id);
        AssertionUtils.must(warehouse.getStatus() == PartnerStatus.DRAFT, Warehouse.INVALID_STATUS);
        warehouseRepository.delete(warehouse);
    }

    @Transactional(rollbackFor = Exception.class)
    public Warehouse enable(Long id) {
        var warehouse = warehouseRepository.require(id);
        warehouse.enable();
        warehouseRepository.save(warehouse);
        return warehouse;
    }

    @Transactional(rollbackFor = Exception.class)
    public Warehouse disable(Long id) {
        var warehouse = warehouseRepository.require(id);
        warehouse.disable();
        warehouseRepository.save(warehouse);
        return warehouse;
    }

    @Transactional(rollbackFor = Exception.class)
    public Warehouse submit(Long id) {
        var warehouse = warehouseRepository.require(id);
        warehouse.submit();
        warehouseRepository.save(warehouse);
        return warehouse;
    }

    @Transactional(readOnly = true)
    public Page<Warehouse> query(WarehouseQuery query, Pageable pageable) {
        var filter = WarehouseFilter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .type(query.getType())
            .status(query.getStatus())
            .build();
        return warehouseRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<Warehouse> list(WarehouseQuery query, Sort sort) {
        var filter = WarehouseFilter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .type(query.getType())
            .status(query.getStatus())
            .build();
        return warehouseRepository.query(filter, sort);
    }
}
