package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.model.dto.MaterialScheduleDto;
import com.motiveschina.erp.application.model.query.MaterialScheduleQuery;
import com.motiveschina.erp.application.service.support.ColorUtils;
import com.motiveschina.erp.application.service.support.MaterialPlanManagerV2;
import com.motiveschina.erp.application.service.support.SizeUtils;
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
            .contracted(query.getContracted())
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
            .withSupplierMaterialColor(ColorUtils.normalizeChineseColor(dto.getSupplierMaterialColor()))
            .withSupplierMaterialSize(SizeUtils.normalizeSize(dto.getSupplierMaterialSize()))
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
            item.withQuantity(itemDto.getQuantity())
                .withSupplierMaterial(scheduleSupplierMaterial)
                .withMaterialCategory(plan.getMaterialCategory());

            if (itemLevel) {
                item.withUnitPrice(itemDto.getUnitPrice());
                item.withSupplierMaterialColor(itemDto.getSupplierMaterialColor());
                item.withSupplierMaterialSize(itemDto.getSupplierMaterialSize());
            } else {
                item.withUnitPrice(dto.getUnitPrice());
                item.withSupplierMaterialColor(dto.getSupplierMaterialColor());
                item.withSupplierMaterialSize(dto.getSupplierMaterialSize());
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
        AssertionUtils.must(!Boolean.TRUE.equals(schedule.getContracted()), MaterialPlanV2.CANNOT_DELETE_SCHEDULE);
        materialPlanManagerV2.deleteSchedule(schedule);
    }

    @Transactional(readOnly = true)
    public List<MaterialSchedule> listByPlanId(Long planId) {
        return materialScheduleRepository.findByPlanId(planId);
    }

}
