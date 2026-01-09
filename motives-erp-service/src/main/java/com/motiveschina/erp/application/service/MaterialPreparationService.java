package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialPreparationDto;
import com.motiveschina.erp.application.model.dto.MaterialPreparationItemDto;
import com.motiveschina.erp.application.model.query.MaterialPreparationQuery;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.order.*;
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
public class MaterialPreparationService {

    private final CustomerRepository customerRepository;
    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;
    private final MaterialPreparationRepository materialPreparationRepository;
    private final MaterialPreparationItemRepository materialPreparationItemRepository;
    private final MaterialPlanManager materialPlanManager;

    @Transactional(rollbackFor = Exception.class)
    public MaterialPreparation save(MaterialPreparationDto dto) {
        var preparation = Optional.ofNullable(dto.getId()).map(materialPreparationRepository::require).orElseGet(MaterialPreparation::new);
        AssertionUtils.must(preparation.getStatus() == null || preparation.getStatus() == MaterialPreparationStatus.DRAFT, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "非草稿不可编辑"));

        preparation.setCustomer(customerRepository.require(dto.getCustomerId()));
        preparation.setStyleNo(dto.getStyleNo());
        preparation.setSeason(dto.getSeason());
        preparation.setCategory(dto.getCategory());
        preparation.setRemark(dto.getRemark());

        if (preparation.isNew()) {
            preparation.setNo(ServiceUtils.nextNo(NoType.MATERIAL_PREPARATION));
            preparation.setStatus(MaterialPreparationStatus.DRAFT);
            preparation.setPurpose(dto.getPurpose());
        }

        return materialPreparationRepository.save(preparation);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var preparation = materialPreparationRepository.require(id);
        AssertionUtils.must(preparation.getStatus() == MaterialPreparationStatus.DRAFT, "非草稿不可删除");
        materialPreparationRepository.delete(preparation);
    }

    @Transactional(readOnly = true)
    public Page<MaterialPreparation> query(MaterialPreparationQuery query, Pageable pageable) {
        var filter = MaterialPreparationFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .status(query.getStatus())
            .build();
        return materialPreparationRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPreparation submit(Long id) {
        var preparation = materialPreparationRepository.require(id);
        preparation.submit();
        materialPreparationRepository.save(preparation);

        materialPlanManager.createFor(preparation);
        return preparation;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPreparation revoke(Long id) {
        var preparation = materialPreparationRepository.require(id);
        preparation.revoke();
        materialPreparationRepository.save(preparation);

        materialPlanManager.removeFor(preparation);
        return preparation;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPreparationItem saveItem(Long orderId, MaterialPreparationItemDto dto) {
        var preparation = materialPreparationRepository.require(orderId);
        AssertionUtils.must(preparation.getStatus() == MaterialPreparationStatus.DRAFT, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "非草稿不可编辑明细"));

        var item = Optional.ofNullable(dto.getId())
            .flatMap(preparation::findItem)
            .orElseGet(preparation::createNewItem);

        MaterialCategory category = preparation.getCategory();
        Material material = materialRepository.require(dto.getMaterialId());
        AssertionUtils.must(material.getCategory() == category, "物料类型不匹配");

        item.setCategory(category);
        item.setMaterial(material);
        item.setColor(dto.getColor());
        item.setSize(dto.getSize());
        item.setQuantity(dto.getQuantity());
        item.setRemark(dto.getRemark());
        item.setSupplier(material.getSupplier());

        materialPreparationItemRepository.save(item);
        materialPreparationRepository.save(preparation);
        return item;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItem(Long orderId, Long itemId) {
        var preparation = materialPreparationRepository.require(orderId);
        AssertionUtils.must(preparation.getStatus() == MaterialPreparationStatus.DRAFT, "非草稿不可删除明细");
        var removed = preparation.removeItems(java.util.List.of(itemId));
        materialPreparationRepository.save(preparation);
        materialPreparationItemRepository.deleteAll(removed);
    }


}


