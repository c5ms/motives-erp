package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.MaterialPlanQuery;
import com.motiveschina.erp.application.service.support.MaterialPlanManager;
import com.motiveschina.erp.domain.plan.material.MaterialPlan;
import com.motiveschina.erp.domain.plan.material.MaterialPlanFilter;
import com.motiveschina.erp.domain.plan.material.MaterialPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MaterialPlanService {

    private final MaterialPlanRepository materialPlanRepository;
    private final MaterialPlanManager materialPlanManager;

    @Transactional(readOnly = true)
    public Page<MaterialPlan> query(MaterialPlanQuery query, Pageable pageable) {
        var filter = MaterialPlanFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .materialName(query.getMaterialName())
            .salesOrderId(query.getSalesOrderId())
            .salesOrderMaterialId(query.getSalesOrderMaterialId())
            .purchaseCompleted(query.getPurchaseCompleted())
            .build();
        return materialPlanRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPlan completePurchase(Long planId) {
        var plan = materialPlanRepository.require(planId);
        materialPlanManager.completePurchase(plan);
        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPlan pendingPurchase(Long planId) {
        var plan = materialPlanRepository.require(planId);
        materialPlanManager.pendingPurchase(plan);
        return plan;
    }
}
