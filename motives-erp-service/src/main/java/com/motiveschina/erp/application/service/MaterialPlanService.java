package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.MaterialPlanQuery;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.production.plan.ProductionSchedule;
import com.motiveschina.erp.domain.production.plan.ProductionScheduleRepository;
import com.motiveschina.erp.domain.purchase.plan.MaterialPlan;
import com.motiveschina.erp.domain.purchase.plan.MaterialPlanFilter;
import com.motiveschina.erp.domain.purchase.plan.MaterialPlanRepository;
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
        // 注意：已移除 ProductionScheduleItem，如需按订单明细计算，请直接从订单获取明细

        return schedules.stream()
            .map(ProductionSchedule::getFactory)
            .toList();
    }
}
