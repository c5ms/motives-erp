package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.MaterialPlanQueryV2;
import com.motiveschina.erp.application.service.support.MaterialPlanManagerV2;
import com.motiveschina.erp.domain.plan.materialv2.MaterialPlanV2;
import com.motiveschina.erp.domain.plan.materialv2.MaterialPlanFilter;
import com.motiveschina.erp.domain.plan.materialv2.MaterialPlanRepositoryV2;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MaterialPlanServiceV2 {

    private final MaterialPlanRepositoryV2 materialPlanRepositoryV2;
    private final MaterialPlanManagerV2 materialPlanManagerV2;

    @Transactional(readOnly = true)
    public Page<MaterialPlanV2> query(MaterialPlanQueryV2 query, Pageable pageable) {
        var filter = MaterialPlanFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .materialName(query.getMaterialName())
            .salesOrderId(query.getSalesOrderId())
            .salesOrderMaterialId(query.getSalesOrderMaterialId())
            .purchaseCompleted(query.getPurchaseCompleted())
            .build();
        return materialPlanRepositoryV2.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPlanV2 completePurchase(Long planId) {
        var plan = materialPlanRepositoryV2.require(planId);
        materialPlanManagerV2.completePurchase(plan);
        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPlanV2 pendingPurchase(Long planId) {
        var plan = materialPlanRepositoryV2.require(planId);
        materialPlanManagerV2.pendingPurchase(plan);
        return plan;
    }
}
