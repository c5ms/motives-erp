package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.MaterialRequestQuery;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MaterialRequestService {

    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialManager materialManager;
    private final ProductionScheduleRepository productionScheduleRepository;

    @Transactional(readOnly = true)
    public Page<MaterialRequest> query(MaterialRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialRequest.class)
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.customer).get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getStyleNo()), (root, q, b) -> b.like(root.get(MaterialRequest.Fields.styleNo), "%" + query.getStyleNo() + "%"))
            .and(StringUtils.isNotBlank(query.getMaterialName()), (root, q, b) -> b.like(root.get(MaterialRequest.Fields.material).get("code"), "%" + query.getMaterialName() + "%"))
            .and(Objects.nonNull(query.getBulkOrderId()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.bulkOrderId), query.getBulkOrderId()))
            .and(Objects.nonNull(query.getBulkMaterialId()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.bulkMaterialId), query.getBulkMaterialId()))
            .and(Objects.nonNull(query.getPurchaseCompleted()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.isCompleted), query.getPurchaseCompleted()))
            .getSpec();
        return materialRequestRepository.findAll(spec, pageable);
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
