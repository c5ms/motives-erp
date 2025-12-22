package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.ProductionPlanQuery;
import com.motiveschina.erp.application.service.support.ProductionPlanManager;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.plan.production.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionPlanService {

    private final ProductionPlanRepository productionPlanRepository;
    private final ProductionPlanManager productionPlanManager;

    @Transactional(readOnly = true)
    public Page<ProductionPlan> query(ProductionPlanQuery query, Pageable pageable) {
        var filter = ProductionPlanFilter.builder()
            .salesOrderId(query.getSalesOrderId())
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
