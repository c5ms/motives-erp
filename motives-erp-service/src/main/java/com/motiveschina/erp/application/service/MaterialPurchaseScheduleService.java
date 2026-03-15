package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialPurchaseScheduleConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseScheduleDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseScheduleQuery;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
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
public class MaterialPurchaseScheduleService {

    private final MaterialManager materialManager;

    private final FactoryRepository factoryRepository;
    private final MaterialRepository materialRepository;
    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPurchaseScheduleConverter materialPurchaseScheduleConverter;

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseScheduleDto> query(MaterialPurchaseScheduleQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialPurchaseSchedule.class)
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> b.equal(root.get(MaterialPurchaseSchedule.Fields.supplier).get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getBulkOrderId()), (root, q, b) -> b.equal(root.get(MaterialPurchaseSchedule.Fields.bulkOrder).get("id"), query.getBulkOrderId()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var bulkOrderSubquery = q.subquery(String.class);
                var bulkOrderRoot = bulkOrderSubquery.from(BulkOrder.class);
                bulkOrderSubquery.select(bulkOrderRoot.get("no").as(String.class))
                    .where(b.equal(bulkOrderRoot.get("id"), root.get(MaterialPurchaseSchedule.Fields.bulkOrder).get("id")));
                return b.like(bulkOrderSubquery, "%" + query.getBulkOrderNo() + "%");
            })
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(MaterialPurchaseSchedule.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getDeliveryDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(MaterialPurchaseSchedule.Fields.deliveryDate), query.getDeliveryDateFrom()))
            .and(Objects.nonNull(query.getDeliveryDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(MaterialPurchaseSchedule.Fields.deliveryDate), query.getDeliveryDateTo()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .getSpec();
        var page = materialPurchaseScheduleRepository.findAll(spec, pageable);
        return page.map(materialPurchaseScheduleConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseScheduleDto save(Long planId, MaterialPurchaseScheduleDto dto) {
        var request = materialRequestRepository.require(planId);
        AssertionUtils.must(request.isEffective(), "物料采购计划已作废，不允许创建或修改采购计划");

        var material = materialRepository.require(dto.getMaterialId());

        var purchaseSchedule = Optional.ofNullable(dto.getId())
            .flatMap(materialPurchaseScheduleRepository::findById)
            .orElseGet(MaterialPurchaseSchedule::new);

        purchaseSchedule.setRequest(request);
        purchaseSchedule.setBulkOrder(request.getBulkOrder());
        purchaseSchedule.setBulkMaterial(request.getBulkMaterial());
        purchaseSchedule.setPurchaseOrder(request.getPurchaseOrder());
        purchaseSchedule.setCustomer(request.getCustomer());
        purchaseSchedule.setPurpose(request.getPurpose());
        purchaseSchedule.setStyle(request.getStyle());
        purchaseSchedule.setIsCustomerSpecified(Boolean.TRUE.equals(request.getIsCustomerSpecified()));
        purchaseSchedule.tidy();
        purchaseSchedule.setMaterial(material);
        purchaseSchedule.setPurchaseQuantity(dto.getPurchaseQuantity());
        purchaseSchedule.setDeliveryDate(dto.getDeliveryDate());
        purchaseSchedule.setRemark(dto.getRemark());
        purchaseSchedule.setReceiveFactory(null != dto.getReceiveFactoryId() ? factoryRepository.require(dto.getReceiveFactoryId()) : null);
        purchaseSchedule.tidy();
        materialManager.createSchedule(purchaseSchedule);
        return materialPurchaseScheduleConverter.toDto(purchaseSchedule);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(Long id) {
        var purchaseSchedule = materialPurchaseScheduleRepository.require(id);
        AssertionUtils.must(purchaseSchedule.getStatus() == MaterialPurchaseScheduleStatus.CONTRACT_PENDING, "已签合同的满足计划不能删除");
        materialManager.deleteSchedule(purchaseSchedule);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseScheduleDto> listByPlanId(Long planId) {
        return materialPurchaseScheduleRepository.findByRequestId(planId).stream()
            .map(materialPurchaseScheduleConverter::toDto)
            .toList();
    }

}
