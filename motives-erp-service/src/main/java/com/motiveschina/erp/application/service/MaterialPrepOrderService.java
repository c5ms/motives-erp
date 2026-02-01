package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialPrepOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPrepOrderItemDto;
import com.motiveschina.erp.application.model.query.MaterialPrepOrderQuery;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.material.prepare.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialPrepOrderService {

    private final CustomerRepository customerRepository;
    private final MaterialRepository materialRepository;
    private final MaterialPrepOrderRepository materialPrepOrderRepository;
    private final MaterialPrepOrderItemRepository materialPrepOrderItemRepository;
    private final MaterialManager materialManager;

    @Transactional(rollbackFor = Exception.class)
    public MaterialPrepOrder save(MaterialPrepOrderDto dto) {
        var preparation = Optional.ofNullable(dto.getId()).map(materialPrepOrderRepository::require).orElseGet(MaterialPrepOrder::new);
        AssertionUtils.must(preparation.getStatus() == null || preparation.getStatus() == MaterialPrepOrderStatus.DRAFT, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "非草稿不可编辑"));

        preparation.setCustomer(customerRepository.require(dto.getCustomerId()));
        preparation.setStyleNo(dto.getStyleNo());
        preparation.setSeason(dto.getSeason());
        preparation.setCategory(dto.getCategory());
        preparation.setRemark(dto.getRemark());

        if (preparation.isNew()) {
            preparation.setNo(ServiceUtils.nextNo(NoType.MATERIAL_PREPARATION));
            preparation.setStatus(MaterialPrepOrderStatus.DRAFT);
            preparation.setPurpose(dto.getPurpose());
        }

        return materialPrepOrderRepository.save(preparation);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var preparation = materialPrepOrderRepository.require(id);
        AssertionUtils.must(preparation.getStatus() == MaterialPrepOrderStatus.DRAFT, "非草稿不可删除");
        materialPrepOrderRepository.delete(preparation);
    }

    @Transactional(readOnly = true)
    public Page<MaterialPrepOrder> query(MaterialPrepOrderQuery query, Pageable pageable) {
        var filter = MaterialPrepOrderFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .status(query.getStatus())
            .build();
        return materialPrepOrderRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPrepOrder submit(Long id) {
        var preparation = materialPrepOrderRepository.require(id);
        preparation.submit();
        materialPrepOrderRepository.save(preparation);

        materialManager.requestFor(preparation);
        return preparation;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPrepOrder revoke(Long id) {
        var preparation = materialPrepOrderRepository.require(id);
        preparation.revoke();
        materialPrepOrderRepository.save(preparation);

        materialManager.removeFor(preparation);
        return preparation;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPrepOrderItem saveItem(Long orderId, MaterialPrepOrderItemDto dto) {
        var preparation = materialPrepOrderRepository.require(orderId);
        AssertionUtils.must(preparation.getStatus() == MaterialPrepOrderStatus.DRAFT, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "非草稿不可编辑明细"));

        var item = Optional.ofNullable(dto.getId())
            .flatMap(preparation::findItem)
            .orElseGet(preparation::createNewItem);

        MaterialCategory category = preparation.getCategory();
        Material material = materialRepository.require(dto.getMaterialId());
        AssertionUtils.must(material.getCategory() == category, "物料类型不匹配");

        item.setCategory(category);
        item.setMaterial(material);
        item.setQuantity(dto.getQuantity());
        item.setRemark(dto.getRemark());
        item.setSupplier(material.getSupplier());

        materialPrepOrderItemRepository.save(item);
        materialPrepOrderRepository.save(preparation);
        return item;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItem(Long orderId, Long itemId) {
        var preparation = materialPrepOrderRepository.require(orderId);
        AssertionUtils.must(preparation.getStatus() == MaterialPrepOrderStatus.DRAFT, "非草稿不可删除明细");
        var removed = preparation.removeItems(java.util.List.of(itemId));
        materialPrepOrderRepository.save(preparation);
        materialPrepOrderItemRepository.deleteAll(removed);
    }


}


