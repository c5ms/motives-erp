package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.model.dto.MaterialScheduleDto;
import com.motiveschina.erp.application.model.query.MaterialScheduleQuery;
import com.motiveschina.erp.application.service.support.MaterialPlanManagerV2;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.plan.materialv2.*;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialScheduleService {

    private final SupplierRepository supplierRepository;
    private final SupplierMaterialRepository supplierMaterialRepository;
    private final MaterialPlanRepositoryV2 materialPlanRepositoryV2;
    private final MaterialScheduleRepository materialScheduleRepository;
    private final MaterialPlanManagerV2 materialPlanManagerV2;

    @Transactional(readOnly = true)
    public Page<MaterialSchedule> query(MaterialScheduleQuery query, Pageable pageable) {
        var filter = MaterialScheduleFilter.builder()
            .supplierId(query.getSupplierId())
            .salesOrderId(query.getSalesOrderId())
            .ordered(query.getOrdered())
            .purchaseOrderId(query.getPurchaseOrderId())
            .build();
        return materialScheduleRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialSchedule saveSchedule(Long planId, MaterialScheduleDto dto) {
        var plan = materialPlanRepositoryV2.require(planId);
        var supplier = supplierRepository.require(dto.getSupplierId());

        var schedule = Optional.ofNullable(dto.getId())
            .flatMap(materialScheduleRepository::findById)
            .orElseGet(() -> MaterialSchedule.create(plan, supplier));

        var itemLevel = dto.getItemLevel() != null ? dto.getItemLevel() : false;
        var scheduleSupplierMaterial = dto.getSupplierMaterialId() != null
            ? supplierMaterialRepository.findById(dto.getSupplierMaterialId()).orElse(null)
            : null;

        schedule.withPlan(plan)
            .withSupplier(supplier)
            .withTimeLimitation(dto.getDeliveryDate())
            .withUnitPrice(dto.getUnitPrice(), dto.getCurrency())
            .withSupplierMaterial(scheduleSupplierMaterial)
            .withSupplierMaterialColor(dto.getSupplierMaterialColor())
            .withItemLevel(itemLevel);

        var items = new ArrayList<MaterialScheduleItem>();
        for (var itemDto : CollectionUtil.emptyIfNull(dto.getItems())) {
            var item = Optional.ofNullable(itemDto.getId())
                .flatMap(schedule::findItem)
                .orElseGet(schedule::createNewItem);
            var planItemId = itemDto.getPlanItemId();
            if (planItemId == null) {
                continue;
            }
            var planItemOpt = plan.findItem(planItemId);
            if (planItemOpt.isEmpty()) {
                continue;
            }
            planItemOpt.ifPresent(item::forPlanItem);
            item.withQuantity(itemDto.getQuantity());

            if (itemLevel) {
                item.withUnitPrice(itemDto.getUnitPrice());
                if (itemDto.getSupplierMaterialId() != null) {
                    var supplierMaterial = supplierMaterialRepository.require(itemDto.getSupplierMaterialId());
                    item.withSupplierMaterial(supplierMaterial);
                } else {
                    item.withSupplierMaterial(null);
                }
                item.withSupplierMaterialColor(itemDto.getSupplierMaterialColor());
            } else {
                item.withUnitPrice(dto.getUnitPrice());
                item.withSupplierMaterial(scheduleSupplierMaterial);
                item.withSupplierMaterialColor(dto.getSupplierMaterialColor());
            }
            items.add(item);
        }
        schedule.setItems(items);
        materialPlanManagerV2.schedule(schedule);
        return schedule;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(Long id) {
        var schedule = materialScheduleRepository.require(id);
        AssertionUtils.must(!Boolean.TRUE.equals(schedule.getOrdered()), MaterialPlanV2.CANNOT_DELETE_SCHEDULE);
        materialPlanManagerV2.deleteSchedule(schedule);
    }

    @Transactional(readOnly = true)
    public List<MaterialSchedule> listByPlanId(Long planId) {
        return materialScheduleRepository.findByPlanId(planId);
    }

}
