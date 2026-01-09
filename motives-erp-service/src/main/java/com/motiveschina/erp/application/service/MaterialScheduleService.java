package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialScheduleDto;
import com.motiveschina.erp.application.model.query.MaterialScheduleQuery;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.plan.material.*;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialScheduleService {

    private final MaterialPlanRepository materialPlanRepository;
    private final MaterialScheduleRepository materialScheduleRepository;
    private final MaterialPlanManager materialPlanManager;
    private final FactoryRepository factoryRepository;
    private final MaterialRepository materialRepository;

    @Transactional(readOnly = true)
    public Page<MaterialSchedule> query(MaterialScheduleQuery query, Pageable pageable) {
        var filter = MaterialScheduleFilter.builder()
            .supplierId(query.getSupplierId())
            .bulkOrderId(query.getBulkOrderId())
            .bulkOrderNo(query.getBulkOrderNo())
            .status(query.getStatus())
            .deliveryDateFrom(query.getDeliveryDateFrom())
            .deliveryDateTo(query.getDeliveryDateTo())
            .build();
        return materialScheduleRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialSchedule saveSchedule(Long planId, MaterialScheduleDto dto) {
        var plan = materialPlanRepository.require(planId);
        AssertionUtils.must(plan.isEffective(), "物料计划已作废，不允许创建或修改采购计划");

        var material = materialRepository.require(dto.getMaterialId());

        var schedule = Optional.ofNullable(dto.getId())
            .flatMap(materialScheduleRepository::findById)
            .orElseGet(() -> MaterialSchedule.create(plan, dto.getDeliveryDate()))
            .setMaterial(material)
            .setRemark(dto.getRemark())
            .setQuantity(dto.getQuantity());

        if (null != dto.getReceiveFactoryId()) {
            var factory = factoryRepository.require(dto.getReceiveFactoryId());
            schedule.setReceiveFactory(factory);
        }

        materialPlanManager.createSchedule(schedule);
        return schedule;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(Long id) {
        var schedule = materialScheduleRepository.require(id);
        AssertionUtils.must(schedule.getStatus() == MaterialScheduleStatus.CONTRACT_PENDING, MaterialPlan.CANNOT_DELETE_SCHEDULE);
        materialPlanManager.deleteSchedule(schedule);
    }

    @Transactional(readOnly = true)
    public List<MaterialSchedule> listByPlanId(Long planId) {
        return materialScheduleRepository.findByPlanId(planId);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialSchedule> batchSaveSchedules(List<MaterialScheduleDto> dtos) {
        var schedules = new java.util.ArrayList<MaterialSchedule>();
        for (var dto : dtos) {
            if (dto.getPlanId() == null) {
                continue;
            }
            var schedule = saveSchedule(dto.getPlanId(), dto);
            schedules.add(schedule);
        }
        return schedules;
    }

}
