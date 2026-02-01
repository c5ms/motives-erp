package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.MaterialRequestQuery;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestFilter;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialRequestService {

    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialManager materialManager;
    private final ProductionScheduleRepository productionScheduleRepository;

    @Transactional(readOnly = true)
    public Page<MaterialRequest> query(MaterialRequestQuery query, Pageable pageable) {
        var filter = MaterialRequestFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .materialName(query.getMaterialName())
            .bulkOrderId(query.getBulkOrderId())
            .bulkMaterialId(query.getBulkMaterialId())
            .purchaseCompleted(query.getPurchaseCompleted())
            .build();
        return materialRequestRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialRequest completePurchase(Long planId) {
        var plan = materialRequestRepository.require(planId);
        materialManager.completePurchase(plan);
        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialRequest pendingPurchase(Long planId) {
        var plan = materialRequestRepository.require(planId);
        materialManager.pendingPurchase(plan);
        return plan;
    }

    @Transactional(readOnly = true)
    public List<Factory> getAvailableReceiveFactories(Long planId) {
        var plan = materialRequestRepository.require(planId);
        if (plan.getBulkOrderId() == null) {
            return List.of();
        }

        var schedules = productionScheduleRepository.findByBulkOrderId(plan.getBulkOrderId());

        // todo 判断下，是否需要根据工厂自动计算采购数量
        // 注意：已移除 ProductionScheduleItem，如需按订单明细计算，请直接从订单获取明细

        return schedules.stream()
            .map(ProductionSchedule::getFactory)
            .toList();
    }
}
