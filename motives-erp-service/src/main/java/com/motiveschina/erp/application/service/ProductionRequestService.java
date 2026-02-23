package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ProductionRequestConverter;
import com.motiveschina.erp.application.model.dto.ProductionRequestDto;
import com.motiveschina.erp.application.model.query.ProductionRequestQuery;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.domain.production.request.ProductionRequest;
import com.motiveschina.erp.domain.production.request.ProductionRequestRepository;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionRequestService {

    private final ProductionRequestRepository productionRequestRepository;
    private final ProductionManager productionManager;
    private final ProductionRequestConverter productionRequestConverter;

    @Transactional(readOnly = true)
    public Page<ProductionRequestDto> query(ProductionRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(ProductionRequest.class)
            .and(Objects.nonNull(query.getBulkOrderId()), (root, qr, builder) -> builder.equal(root.get(ProductionRequest.Fields.bulkOrderId), query.getBulkOrderId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, qr, builder) -> builder.equal(root.get(ProductionRequest.Fields.customer).get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getStyleNo()), (root, qr, builder) -> builder.like(root.get(ProductionRequest.Fields.styleNo), "%" + query.getStyleNo() + "%"))
            .and(Objects.nonNull(query.getScheduleCompleted()), (root, qr, builder) -> builder.equal(root.get(ProductionRequest.Fields.scheduleCompleted), query.getScheduleCompleted()))
            .and(Objects.nonNull(query.getProductionCompleted()), (root, qr, builder) -> builder.equal(root.get(ProductionRequest.Fields.productionCompleted), query.getProductionCompleted()))
            .getSpec();
        var page = productionRequestRepository.findAll(spec, pageable);
        return page.map(productionRequestConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionRequestDto completeSchedule(Long planId) {
        var plan = productionRequestRepository.require(planId);
        productionManager.completeSchedule(plan);
        return productionRequestConverter.toDto(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionRequestDto pendingSchedule(Long planId) {
        var plan = productionRequestRepository.require(planId);
        productionManager.pendingSchedule(plan);
        return productionRequestConverter.toDto(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionRequestDto completeProduction(Long planId) {
        var plan = productionRequestRepository.require(planId);
        productionManager.completeProduction(plan);
        return productionRequestConverter.toDto(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionRequestDto pendingProduction(Long planId) {
        var plan = productionRequestRepository.require(planId);
        productionManager.pendingProduction(plan);
        return productionRequestConverter.toDto(plan);
    }

    @Transactional(readOnly = true)
    public Optional<ProductionRequestDto> getById(Long id) {
        return productionRequestRepository.findById(id).map(productionRequestConverter::toDto);
    }
}
