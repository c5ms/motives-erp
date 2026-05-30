package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.FactoryConverter;
import com.motiveschina.erp.application.converter.MaterialBatchConverter;
import com.motiveschina.erp.application.converter.MaterialRequestConverter;
import com.motiveschina.erp.application.converter.MaterialTransferScheduleConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.infra.UserPermissionChecker;
import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.dto.MaterialTransferScheduleDto;
import com.motiveschina.erp.application.model.query.MaterialRequestQuery;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleRepository;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestCategory;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialRequestService {

    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialRequestConverter materialRequestConverter;
    private final FactoryConverter factoryConverter;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final MaterialBatchConverter materialBatchConverter;
    private final MaterialTransferScheduleRepository materialTransferScheduleRepository;
    private final MaterialTransferScheduleConverter materialTransferScheduleConverter;

    @Transactional(readOnly = true)
    public Optional<MaterialRequestDto> getById(Long id) {
        return materialRequestRepository.findByIdWithDetail(id).map(materialRequestConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<MaterialRequestDto> query(MaterialRequestQuery query, Pageable pageable) {
        MaterialRequestCategory category = StringUtils.isNotBlank(query.getCategory())
            ? MaterialRequestCategory.valueOf(query.getCategory())
            : MaterialRequestCategory.BULK;

        var currentUser = ServiceUtils.getCurrentUser();
        var purchasePositions = currentUser.getPurchasePositions();

        var spec = Specifications.query(MaterialRequest.class)
            .and((root, q, b) -> b.equal(root.get(MaterialRequest.Fields.category), category))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.customer).get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getMaterialName()), (root, q, b) -> b.like(root.get(MaterialRequest.Fields.material).get("code"), "%" + query.getMaterialName() + "%"))
            .and(Objects.nonNull(query.getBulkOrderId()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.bulkOrder).get("id"), query.getBulkOrderId()))
            .and(Objects.nonNull(query.getBulkMaterialId()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.bulkMaterial).get("id"), query.getBulkMaterialId()))
            .and(Objects.nonNull(query.getPurchaseCompleted()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.isPurchased), query.getPurchaseCompleted()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> b.like(root.get(MaterialRequest.Fields.bulkOrder).get("no"), "%" + query.getBulkOrderNo().trim() + "%"))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> b.equal(root.get("supplier").get("id"), query.getSupplierId()))
            .and(query.getPositionIds() != null && !query.getPositionIds().isEmpty(), (root, q, b) -> root.get(MaterialRequest.Fields.bulkMaterial).get("purchasePosition").get("id").in(query.getPositionIds()))
            .and(UserPermissionChecker.shouldFilterByPurchasePosition(currentUser), (root, q, b) -> {
                if (purchasePositions == null || purchasePositions.isEmpty()) {
                    return b.isNull(root.get(MaterialRequest.Fields.bulkMaterial).get("purchasePosition"));
                }
                return b.or(
                    b.isNull(root.get(MaterialRequest.Fields.bulkMaterial).get("purchasePosition")),
                    root.get(MaterialRequest.Fields.bulkMaterial).get("purchasePosition").get("id").in(purchasePositions)
                );
            })
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.factory).get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getIsReady()), (root, q, b) -> b.equal(root.get(MaterialRequest.Fields.isReady), query.getIsReady()))
            .getSpec();
        return materialRequestRepository.findAll(spec, pageable).map(materialRequestConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<FactoryDto> getReceiveFactories(Long requestId) {
        var request = materialRequestRepository.require(requestId, "采购需求不存在");
        if (request.getBulkOrder() == null) {
            return Collections.emptyList();
        }
        return productionScheduleRepository.findByBulkOrderId(request.getBulkOrder().getId())
            .map(schedule -> factoryConverter.toDto(schedule.getFactory()))
            .map(List::of)
            .orElse(Collections.emptyList());
    }

    @Transactional
    public void markReady(Long id) {
        var request = materialRequestRepository.require(id, "物料需求不存在");
        request.markReady();
    }

    @Transactional(readOnly = true)
    public List<MaterialBatchDto> listReceiptItems(Long id) {
        return materialBatchRepository.findByMaterialRequestId(id).stream()
            .map(materialBatchConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialTransferScheduleDto> listTransferSchedules(Long id) {
        return materialTransferScheduleRepository.findByRequestId(id).stream()
            .map(materialTransferScheduleConverter::toDto)
            .toList();
    }

}
