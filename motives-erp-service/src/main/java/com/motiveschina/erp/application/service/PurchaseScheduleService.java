package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.PurchaseScheduleConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.infra.UserPermissionChecker;
import com.motiveschina.erp.application.model.dto.PurchaseScheduleDto;
import com.motiveschina.erp.application.model.query.PurchaseScheduleQuery;
import com.motiveschina.erp.application.manager.PurchaseManager;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleStatus;
import com.motiveschina.erp.domain.purchase.order.PurchasePurpose;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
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
public class PurchaseScheduleService {

    private final PurchaseManager purchaseManager;

    private final MaterialRepository materialRepository;
    private final MaterialRequestRepository materialRequestRepository;
    private final PurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final PurchaseScheduleConverter materialPurchaseScheduleConverter;

    @Transactional(readOnly = true)
    public Page<PurchaseScheduleDto> query(PurchaseScheduleQuery query, Pageable pageable) {
        var currentUser = ServiceUtils.getCurrentUser();
        var userPositionIds = currentUser.getPurchasePositions();

        var spec = Specifications.query(PurchaseSchedule.class)
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> b.equal(root.get(PurchaseSchedule.Fields.supplier).get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getBulkOrderId()), (root, q, b) -> b.equal(root.get(PurchaseSchedule.Fields.bulkOrder).get("id"), query.getBulkOrderId()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var bulkOrderSubquery = q.subquery(String.class);
                var bulkOrderRoot = bulkOrderSubquery.from(BulkOrder.class);
                bulkOrderSubquery.select(bulkOrderRoot.get("no").as(String.class))
                    .where(b.equal(bulkOrderRoot.get("id"), root.get(PurchaseSchedule.Fields.bulkOrder).get("id")));
                return b.like(bulkOrderSubquery, "%" + query.getBulkOrderNo() + "%");
            })
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(PurchaseSchedule.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getPositionId()), (root, q, b) -> b.equal(root.get(PurchaseSchedule.Fields.purchasePosition).get("id"), query.getPositionId()))
            .and(query.getPositionIds() != null && !query.getPositionIds().isEmpty(), (root, q, b) -> root.get(PurchaseSchedule.Fields.purchasePosition).get("id").in(query.getPositionIds()))
            .and(UserPermissionChecker.shouldFilterByPurchasePosition(currentUser), (root, q, b) -> {
                if (userPositionIds == null || userPositionIds.isEmpty()) {
                    return b.isNull(root.get(PurchaseSchedule.Fields.purchasePosition));
                }
                return b.or(
                    b.isNull(root.get(PurchaseSchedule.Fields.purchasePosition)),
                    root.get(PurchaseSchedule.Fields.purchasePosition).get("id").in(userPositionIds)
                );
            })
            .getSpec();
        var page = materialPurchaseScheduleRepository.findAll(spec, pageable);
        return page.map(materialPurchaseScheduleConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseScheduleDto save(Long planId, PurchaseScheduleDto dto) {
        var request = materialRequestRepository.require(planId);
        AssertionUtils.must(request.isEffective(), "物料采购计划已作废，不允许创建或修改采购计划");

        var material = materialRepository.require(dto.getMaterialId());

        var purchaseSchedule = Optional.ofNullable(dto.getId())
            .flatMap(materialPurchaseScheduleRepository::findById)
            .orElseGet(PurchaseSchedule::new);

        purchaseSchedule.setRequest(request);
        purchaseSchedule.setBulkOrder(request.getBulkOrder());
        purchaseSchedule.setBulkMaterial(request.getBulkMaterial());
        purchaseSchedule.setCustomer(request.getCustomer());
        purchaseSchedule.setPurpose(PurchasePurpose.BULK);
        purchaseSchedule.setStyle(request.getStyle());
        purchaseSchedule.setIsCustomerSpecified(Boolean.TRUE.equals(request.getIsCustomerSpecified()));
        if (request.getBulkMaterial() != null) {
            purchaseSchedule.setPurchasePosition(request.getBulkMaterial().getPurchasePosition());
        }
        purchaseSchedule.tidy();
        purchaseSchedule.setMaterial(material);
        purchaseSchedule.setPurchaseQuantity(dto.getPurchaseQuantity());
        purchaseSchedule.setRemark(dto.getRemark());
        purchaseSchedule.tidy();
        purchaseManager.createSchedule(purchaseSchedule);
        return materialPurchaseScheduleConverter.toDto(purchaseSchedule);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(Long id) {
        var purchaseSchedule = materialPurchaseScheduleRepository.require(id);
        AssertionUtils.must(purchaseSchedule.getStatus() == PurchaseScheduleStatus.CONTRACT_PENDING, "已签合同的满足计划不能删除");
        purchaseManager.deleteSchedule(purchaseSchedule);
    }

    @Transactional(readOnly = true)
    public List<PurchaseScheduleDto> listByPlanId(Long planId) {
        return materialPurchaseScheduleRepository.findByRequestId(planId).stream()
            .map(materialPurchaseScheduleConverter::toDto)
            .toList();
    }

}
