package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.ProductionPlanQuery;
import com.motiveschina.erp.application.service.support.ProductionPlanManager;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.plan.production.*;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionPlanService {

    private final ProductionPlanRepository productionPlanRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final FactoryRepository factoryRepository;
    private final ProductionPlanManager productionPlanManager;

    @Transactional(readOnly = true)
    public Page<ProductionPlan> query(ProductionPlanQuery query, Pageable pageable) {
        var filter = ProductionPlanFilter.builder()
            .salesOrderId(query.getSalesOrderId())
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .scheduleCompleted(query.getScheduleCompleted())
            .productionCompleted(query.getProductionCompleted())
            .build();
        return productionPlanRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSchedule saveSchedule(Long planId, ProductionScheduleDto dto) {
        var schedule = Optional.ofNullable(dto.getId())
            .map(productionScheduleRepository::require)
            .orElseGet(ProductionSchedule::new);

        var plan = productionPlanRepository.require(planId);
        var factory = factoryRepository.require(dto.getFactoryId());
        schedule.withPlan(plan)
            .withFactory(factory)
            .withTimeLimitation(dto.getDeliveryDate(), dto.getFabricArrivalDate())
            .withUnitPrice(dto.getUnitPrice(), dto.getCurrency());

        var items = new ArrayList<ProductionScheduleItem>();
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
            items.add(item);
        }

        schedule.setItems(items);
        productionScheduleRepository.save(schedule);
        return schedule;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(Long id) {
        var schedule = productionScheduleRepository.require(id);
        AssertionUtils.must(schedule.getStatus() == ProductionScheduleStatus.DRAFT || schedule.getStatus() == ProductionScheduleStatus.CANCELLED, ProductionSchedule.INVALID_STATUS);
        productionScheduleRepository.delete(schedule);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSchedule submitSchedule(Long id) {
        var schedule = productionScheduleRepository.require(id);
        var plan = schedule.getPlan();
        plan.submit(schedule);
        productionPlanRepository.save(plan);
        return schedule;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSchedule cancelSchedule(Long id) {
        var schedule = productionScheduleRepository.require(id);
        var plan = schedule.getPlan();
        plan.cancel(schedule);
        productionPlanRepository.save(plan);
        return schedule;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionPlan completeSchedule(Long planId) {
        var plan = productionPlanRepository.require(planId);
        productionPlanManager.completeSchedule(plan);
        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionPlan unCompleteSchedule(Long planId) {
        var plan = productionPlanRepository.require(planId);
        productionPlanManager.unCompleteSchedule(plan);
        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionPlan completeProduction(Long planId) {
        var plan = productionPlanRepository.require(planId);
        productionPlanManager.completeProduction(plan);
        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionPlan unCompleteProduction(Long planId) {
        var plan = productionPlanRepository.require(planId);
        productionPlanManager.unCompleteProduction(plan);
        return plan;
    }
}
