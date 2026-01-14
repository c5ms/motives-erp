package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.MaterialPlanQuery;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.plan.material.MaterialPlan;
import com.motiveschina.erp.domain.plan.material.MaterialPlanFilter;
import com.motiveschina.erp.domain.plan.material.MaterialPlanItem;
import com.motiveschina.erp.domain.plan.material.MaterialPlanRepository;
import com.motiveschina.erp.domain.plan.production.ProductionSchedule;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleContractStatus;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleItem;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialPlanService {

    private final MaterialPlanRepository materialPlanRepository;
    private final MaterialPlanManager materialPlanManager;
    private final ProductionScheduleRepository productionScheduleRepository;

    @Transactional(readOnly = true)
    public Page<MaterialPlan> query(MaterialPlanQuery query, Pageable pageable) {
        var filter = MaterialPlanFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .materialName(query.getMaterialName())
            .bulkOrderId(query.getBulkOrderId())
            .bulkMaterialId(query.getBulkMaterialId())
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

    @Transactional(readOnly = true)
    public List<Factory> getAvailableReceiveFactories(Long planId) {
        var plan = materialPlanRepository.require(planId);
        if (plan.getBulkOrderId() == null) {
            return List.of();
        }

        var schedules = productionScheduleRepository.findByBulkOrderId(plan.getBulkOrderId());

        // todo 判断下，是否需要根据工厂自动计算采购数量
        for (ProductionSchedule schedule : schedules) {
            for (ProductionScheduleItem scheduleItem : schedule.getItems()) {
                for (MaterialPlanItem planItem : plan.getItems()) {
                    if (planItem.getBulkOrderItemId().equals(scheduleItem.getBulkOrderItemId())) {
                        System.out.println(schedule.getFactory().getName());
                        System.out.println(scheduleItem.getBulkOrderItemId());
                        System.out.println(planItem.getDemandQty());
                    }
                }
            }
        }

        return schedules.stream()
            .map(ProductionSchedule::getFactory)
            .toList();
    }
}
