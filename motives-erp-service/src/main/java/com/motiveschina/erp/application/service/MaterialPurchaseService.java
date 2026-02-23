package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialPurchaseConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseQuery;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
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
public class MaterialPurchaseService {

    private final MaterialManager materialManager;

    private final FactoryRepository factoryRepository;
    private final MaterialRepository materialRepository;
    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final MaterialPurchaseConverter materialPurchaseConverter;

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseDto> query(MaterialPurchaseQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialPurchase.class)
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> b.equal(root.get(MaterialPurchase.Fields.supplier).get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getBulkOrderId()), (root, q, b) -> b.equal(root.get(MaterialPurchase.Fields.bulkOrderId), query.getBulkOrderId()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var bulkOrderSubquery = q.subquery(String.class);
                var bulkOrderRoot = bulkOrderSubquery.from(BulkOrder.class);
                bulkOrderSubquery.select(bulkOrderRoot.get("no").as(String.class))
                    .where(b.equal(bulkOrderRoot.get("id"), root.get(MaterialPurchase.Fields.bulkOrderId)));
                return b.like(bulkOrderSubquery, "%" + query.getBulkOrderNo() + "%");
            })
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(MaterialPurchase.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getDeliveryDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(MaterialPurchase.Fields.deliveryDate), query.getDeliveryDateFrom()))
            .and(Objects.nonNull(query.getDeliveryDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(MaterialPurchase.Fields.deliveryDate), query.getDeliveryDateTo()))
            .getSpec();
        var page = materialPurchaseRepository.findAll(spec, pageable);
        return page.map(materialPurchaseConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseDto save(Long planId, MaterialPurchaseDto dto) {
        var plan = materialRequestRepository.require(planId);
        AssertionUtils.must(plan.isEffective(), "物料采购计划已作废，不允许创建或修改采购计划");

        var material = materialRepository.require(dto.getMaterialId());

        var schedule = Optional.ofNullable(dto.getId())
            .flatMap(materialPurchaseRepository::findById)
            .orElseGet(() -> MaterialPurchase.create(plan, dto.getDeliveryDate()))
            .setMaterial(material)
            .setRemark(dto.getRemark())
            .setScheduleQty(dto.getScheduleQty())
            .setReceiveFactory(Optional.ofNullable(dto.getReceiveFactoryId()).map(factoryRepository::require).orElse(null));

        materialManager.createSchedule(schedule);
        return materialPurchaseConverter.toDto(schedule);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(Long id) {
        var schedule = materialPurchaseRepository.require(id);
        AssertionUtils.must(schedule.getStatus() == MaterialPurchaseStatus.CONTRACT_PENDING, "已签合同的满足计划不能删除");
        materialManager.deleteSchedule(schedule);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseDto> listByPlanId(Long planId) {
        return materialPurchaseRepository.findByRequestId(planId).stream()
            .map(materialPurchaseConverter::toDto)
            .toList();
    }

}
