package com.motiveschina.erp.application.service;

import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.MaterialBatchConverter;
import com.motiveschina.erp.application.converter.MaterialTransferScheduleConverter;
import com.motiveschina.erp.application.converter.ProductionMaterialRequestConverter;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.MaterialTransferScheduleDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.query.ProductionMaterialRequestQuery;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleRepository;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptReceiveStatus;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequest;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProductionMaterialRequestService {

    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;
    private final ProductionMaterialRequestConverter productionMaterialRequestConverter;
    private final MaterialBatchRepository materialBatchRepository;
    private final MaterialTransferScheduleRepository materialTransferScheduleRepository;
    private final MaterialBatchConverter materialBatchConverter;
    private final MaterialTransferScheduleConverter transferScheduleConverter;

    @Transactional(readOnly = true)
    public Page<ProductionMaterialRequestDto> query(ProductionMaterialRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(ProductionMaterialRequest.class)
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> b.equal(root.get(ProductionMaterialRequest.Fields.factory).get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(ProductionMaterialRequest.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get(ProductionMaterialRequest.Fields.style).get("id"), query.getStyleId()))
            .and(StrUtil.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> b.like(root.get(ProductionMaterialRequest.Fields.bulkOrder).get("no"), "%" + query.getBulkOrderNo() + "%"))
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> b.equal(root.get(ProductionMaterialRequest.Fields.supplier).get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getIsReady()), (root, q, b) -> b.equal(root.get(ProductionMaterialRequest.Fields.isReady), query.getIsReady()))
            .getSpec();
        var page = productionMaterialRequestRepository.findAll(spec, pageable);
        return page.map(productionMaterialRequestConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialRequestDto markReady(Long id, Boolean isReady) {
        var request = productionMaterialRequestRepository.require(id);
        request.setIsReady(isReady);
        var saved = productionMaterialRequestRepository.save(request);
        return productionMaterialRequestConverter.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<MaterialBatchDto> listReceiptItems(Long pmrId) {
        return materialBatchRepository.findByPmrIdAndReceiveStatus(pmrId, MaterialReceiptReceiveStatus.RECEIVED)
            .stream()
            .map(materialBatchConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialTransferScheduleDto> listTransferSchedules(Long pmrId) {
        return materialTransferScheduleRepository.findByProductionMaterialRequestId(pmrId)
            .stream()
            .map(transferScheduleConverter::toDto)
            .toList();
    }
}
