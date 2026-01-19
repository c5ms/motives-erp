package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.ProductionPlanQuery;
import com.motiveschina.erp.application.service.manager.ProductionPlanManager;
import com.motiveschina.erp.domain.production.plan.ProductionPlan;
import com.motiveschina.erp.domain.production.plan.ProductionPlanFilter;
import com.motiveschina.erp.domain.production.plan.ProductionPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductionPlanService {

    private final ProductionPlanRepository productionPlanRepository;
    private final ProductionPlanManager productionPlanManager;

    @Transactional(readOnly = true)
    public Page<ProductionPlan> query(ProductionPlanQuery query, Pageable pageable) {
        var filter = ProductionPlanFilter.builder()
            .bulkOrderId(query.getBulkOrderId())
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .scheduleCompleted(query.getScheduleCompleted())
            .productionCompleted(query.getProductionCompleted())
            .build();
        return productionPlanRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionPlan completeSchedule(Long planId) {
        var plan = productionPlanRepository.require(planId);
        productionPlanManager.completeSchedule(plan);
        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionPlan pendingSchedule(Long planId) {
        var plan = productionPlanRepository.require(planId);
        productionPlanManager.pendingSchedule(plan);
        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionPlan completeProduction(Long planId) {
        var plan = productionPlanRepository.require(planId);
        productionPlanManager.completeProduction(plan);
        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionPlan pendingProduction(Long planId) {
        var plan = productionPlanRepository.require(planId);
        productionPlanManager.pendingProduction(plan);
        return plan;
    }
}
