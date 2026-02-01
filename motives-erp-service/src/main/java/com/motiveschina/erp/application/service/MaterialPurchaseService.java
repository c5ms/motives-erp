package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseQuery;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.domain.common.material.MaterialPrice;
import com.motiveschina.erp.domain.common.material.MaterialPriceRepository;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseFilter;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialPurchaseService {

    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final MaterialManager materialManager;
    private final FactoryRepository factoryRepository;
    private final MaterialRepository materialRepository;
    private final MaterialPriceRepository materialPriceRepository;

    @Transactional(readOnly = true)
    public Page<com.motiveschina.erp.domain.material.purchase.MaterialPurchase> query(MaterialPurchaseQuery query, Pageable pageable) {
        var filter = MaterialPurchaseFilter.builder()
            .supplierId(query.getSupplierId())
            .bulkOrderId(query.getBulkOrderId())
            .bulkOrderNo(query.getBulkOrderNo())
            .status(query.getStatus())
            .deliveryDateFrom(query.getDeliveryDateFrom())
            .deliveryDateTo(query.getDeliveryDateTo())
            .build();
        return materialPurchaseRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public com.motiveschina.erp.domain.material.purchase.MaterialPurchase saveSchedule(Long planId, MaterialPurchaseDto dto) {
        var plan = materialRequestRepository.require(planId);
        AssertionUtils.must(plan.isEffective(), "物料采购计划已作废，不允许创建或修改采购计划");

        var material = materialRepository.require(dto.getMaterialId());

        MaterialPrice materialPrice = null;
        if (dto.getMaterialPriceId() != null) {
            materialPrice = materialPriceRepository.require(dto.getMaterialPriceId());
            AssertionUtils.must(materialPrice.getMaterial().hasTheSameId( material), "物料价格与所选物料不匹配");
        }

        var schedule = Optional.ofNullable(dto.getId())
            .flatMap(materialPurchaseRepository::findById)
            .orElseGet(() -> com.motiveschina.erp.domain.material.purchase.MaterialPurchase.create(plan, dto.getDeliveryDate()))
            .setMaterial(material, materialPrice)
            .setRemark(dto.getRemark())
            .setScheduleQty(dto.getScheduleQty());

        if (null != dto.getReceiveFactoryId()) {
            var factory = factoryRepository.require(dto.getReceiveFactoryId());
            schedule.setReceiveFactory(factory);
        }

        materialManager.createSchedule(schedule);
        return schedule;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(Long id) {
        var schedule = materialPurchaseRepository.require(id);
        AssertionUtils.must(schedule.getStatus() == MaterialPurchaseStatus.CONTRACT_PENDING, "已签合同的满足计划不能删除");
        materialManager.deleteSchedule(schedule);
    }

    @Transactional(readOnly = true)
    public List<com.motiveschina.erp.domain.material.purchase.MaterialPurchase> listByPlanId(Long planId) {
        return materialPurchaseRepository.findByRequestId(planId);
    }

}
