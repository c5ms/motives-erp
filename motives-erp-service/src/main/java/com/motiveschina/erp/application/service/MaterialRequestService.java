package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.FactoryConverter;
import com.motiveschina.erp.application.converter.MaterialRequestConverter;
import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.query.MaterialRequestQuery;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialRequestService {

    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialManager materialManager;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final StyleRepository styleRepository;
    private final MaterialRequestConverter materialRequestConverter;
    private final FactoryConverter factoryConverter;

    @Transactional(readOnly = true)
    public Optional<MaterialRequestDto> getById(Long id) {
        return materialRequestRepository.findById(id).map(materialRequestConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<MaterialRequestDto> query(MaterialRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialRequest.class)
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.customer).get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getMaterialName()), (root, q, b) -> b.like(root.get(MaterialRequest.Fields.material).get("code"), "%" + query.getMaterialName() + "%"))
            .and(Objects.nonNull(query.getBulkOrderId()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.bulkOrderId), query.getBulkOrderId()))
            .and(Objects.nonNull(query.getBulkMaterialId()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.bulkMaterialId), query.getBulkMaterialId()))
            .and(Objects.nonNull(query.getPurchaseCompleted()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.isCompleted), query.getPurchaseCompleted()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> b.like(root.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> b.equal(root.get("supplier").get("id"), query.getSupplierId()))
            .getSpec();
        return materialRequestRepository.findAll(spec, pageable).map(materialRequestConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialRequestDto completePurchase(Long planId) {
        var plan = materialRequestRepository.require(planId);
        materialManager.completePurchase(plan);
        return materialRequestConverter.toDto(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialRequestDto pendingPurchase(Long planId) {
        var plan = materialRequestRepository.require(planId);
        materialManager.pendingPurchase(plan);
        return materialRequestConverter.toDto(plan);
    }

    @Transactional(readOnly = true)
    public List<FactoryDto> getAvailableReceiveFactories(Long planId) {
        var plan = materialRequestRepository.require(planId);
        if (plan.getBulkOrderId() == null) {
            return List.of();
        }

        var schedules = productionScheduleRepository.findByBulkOrderId(plan.getBulkOrderId());

        return schedules.stream()
            .map(ProductionSchedule::getFactory)
            .map(factoryConverter::toDto)
            .toList();
    }
}
