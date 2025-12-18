package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.ProductionPlanQuery;
import com.motiveschina.erp.domain.plan.production.ProductionPlan;
import com.motiveschina.erp.domain.plan.production.ProductionPlanFilter;
import com.motiveschina.erp.domain.plan.production.ProductionPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductionPlanService {

    private final ProductionPlanRepository productionPlanRepository;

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
}
