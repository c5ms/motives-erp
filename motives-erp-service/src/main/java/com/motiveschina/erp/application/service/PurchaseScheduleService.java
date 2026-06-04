package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.PurchaseScheduleConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.PurchaseScheduleDto;
import com.motiveschina.erp.application.model.query.PurchaseScheduleQuery;
import com.motiveschina.erp.application.manager.PurchaseManager;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.material.price.MaterialPrice;
import com.motiveschina.erp.domain.material.price.MaterialPriceRepository;
import com.motiveschina.erp.domain.material.price.MaterialPriceStatus;
import com.motiveschina.erp.domain.material.price.MaterialPriceType;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleStatus;
import com.motiveschina.erp.domain.core.model.PurchasePurpose;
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
    private final MaterialPriceRepository materialPriceRepository;
    private final MaterialRepository materialRepository;
    private final MaterialRequestRepository materialRequestRepository;
    private final PurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final PurchaseScheduleConverter materialPurchaseScheduleConverter;

    @Transactional(readOnly = true)
    public Page<PurchaseScheduleDto> query(PurchaseScheduleQuery query, Pageable pageable) {
        var currentUser = ServiceUtils.getCurrentUser();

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
            .and(currentUser.hasPurchasePositionRestriction(), (root, q, b) -> b.or(
                b.isNull(root.get(PurchaseSchedule.Fields.purchasePosition)),
                root.get(PurchaseSchedule.Fields.purchasePosition).get("id").in(currentUser.getPurchasePositions())
            ))
            .getSpec();
        var page = materialPurchaseScheduleRepository.findAll(spec, pageable);
        return page.map(materialPurchaseScheduleConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseScheduleDto save(Long planId, PurchaseScheduleDto dto) {
        var request = materialRequestRepository.require(planId);
        AssertionUtils.must(request.isEffective(), "物料采购计划已作废，不允许创建或修改采购计划");

        AssertionUtils.must(dto.getMaterialPriceId() != null, "必须选择物料价格");
        var materialPrice = materialPriceRepository.require(dto.getMaterialPriceId());
        AssertionUtils.must(materialPrice.getStatus() == MaterialPriceStatus.ENABLED, "价格必须为已生效状态");

        // 规则：新增时价格必须启用生效（disabled=false/null）
        // 规则：修改时如果价格ID变更，新价格必须启用生效
        // 规则：修改时如果价格ID不变，允许保持原价格（即使已禁用）
        if (dto.getId() == null) {
            AssertionUtils.must(!Boolean.TRUE.equals(materialPrice.getDisabled()), "价格必须为启用状态");
        } else {
            var existingSchedule = materialPurchaseScheduleRepository.findById(dto.getId());
            if (existingSchedule.isPresent()) {
                var existingPriceId = existingSchedule.get().getMaterialPrice().getId();
                if (!Objects.equals(existingPriceId, dto.getMaterialPriceId())) {
                    AssertionUtils.must(!Boolean.TRUE.equals(materialPrice.getDisabled()), "新价格必须为启用状态");
                }
            }
        }

        var material = materialRepository.require(dto.getMaterialId());
        AssertionUtils.must(materialPrice.getMaterial().hasTheSameId(material), "价格的物料不匹配");

        if (materialPrice.getPriceType() == MaterialPriceType.EXCLUSIVE) {
            AssertionUtils.must(materialPrice.getCustomer() != null && request.getCustomer() != null,
                "独占价客户不匹配");
            AssertionUtils.must(materialPrice.getCustomer().hasTheSameId(request.getCustomer()),
                "独占价客户不匹配");
        }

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
        purchaseSchedule.setMaterial(material);
        purchaseSchedule.setMaterialPrice(materialPrice);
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
