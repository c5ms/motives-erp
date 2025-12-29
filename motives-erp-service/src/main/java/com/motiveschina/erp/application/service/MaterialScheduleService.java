package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.model.dto.MaterialScheduleDto;
import com.motiveschina.erp.application.model.query.MaterialScheduleQuery;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.plan.material.*;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.BooleanUtils;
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
    private final MaterialPlanRepository materialPlanRepository;
    private final MaterialScheduleRepository materialScheduleRepository;
    private final MaterialPlanManager materialPlanManager;

    @Transactional(readOnly = true)
    public Page<MaterialSchedule> query(MaterialScheduleQuery query, Pageable pageable) {
        var filter = MaterialScheduleFilter.builder()
            .supplierId(query.getSupplierId())
            .bulkOrderId(query.getBulkOrderId())
            .build();
        return materialScheduleRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialSchedule saveSchedule(Long planId, MaterialScheduleDto dto) {
        var plan = materialPlanRepository.require(planId);
        var supplier = supplierRepository.require(dto.getSupplierId());
        var itemLevel = BooleanUtils.isTrue(dto.getItemLevel());
        var supplierMaterial = supplierMaterialRepository.require(dto.getSupplierMaterialId());

        var schedule = Optional.ofNullable(dto.getId())
            .flatMap(materialScheduleRepository::findById)
            .orElseGet(() -> MaterialSchedule.create(plan, supplier, supplierMaterial))
            .withDeliveryDate(dto.getDeliveryDate())
            .withUnitPrice(dto.getUnitPrice(), dto.getCurrency())
            .withSupplierMaterialColor(dto.getSupplierMaterialColor())
            .withSupplierMaterialSize(dto.getSupplierMaterialSize())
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
            planItemOpt.ifPresent(item::setPlanItem);
            item.setQuantity(itemDto.getQuantity())
                .setUnitPrice(schedule.getUnitPrice())
                .setSupplierMaterialColor(schedule.getSupplierMaterialColor())
                .setSupplierMaterialSize(schedule.getSupplierMaterialSize());

            if (itemLevel) {
                item.setUnitPrice(itemDto.getUnitPrice())
                    .setSupplierMaterialColor(itemDto.getSupplierMaterialColor())
                    .setSupplierMaterialSize(itemDto.getSupplierMaterialSize());
            }

            items.add(item);
        }
        schedule.setItems(items);
        materialPlanManager.schedule(schedule);
        return schedule;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(Long id) {
        var schedule = materialScheduleRepository.require(id);
        AssertionUtils.must(schedule.getContractStatus()==MaterialScheduleContractStatus.PENDING, MaterialPlan.CANNOT_DELETE_SCHEDULE);
        materialPlanManager.deleteSchedule(schedule);
    }

    @Transactional(readOnly = true)
    public List<MaterialSchedule> listByPlanId(Long planId) {
        return materialScheduleRepository.findByPlanId(planId);
    }

}
