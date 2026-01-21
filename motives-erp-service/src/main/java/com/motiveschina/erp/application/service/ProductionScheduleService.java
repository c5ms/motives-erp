package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.UpdateScheduleProductionInfoCommand;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.ProductionScheduleQuery;
import com.motiveschina.erp.application.service.manager.ProductionPlanManager;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.production.plan.*;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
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
public class ProductionScheduleService {

    private final FactoryRepository factoryRepository;
    private final ProductionPlanRepository productionPlanRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionReportRepository productionReportRepository;
    private final ProductionPlanManager productionPlanManager;

    @Transactional(readOnly = true)
    public Page<ProductionSchedule> query(ProductionScheduleQuery query, Pageable pageable) {
        var filter = ProductionScheduleFilter.builder()
            .factoryId(query.getFactoryId())
            .bulkOrderId(query.getBulkOrderId())
            .contractStatus(query.getContractStatus())
            .contractId(query.getContractId())
            .build();
        return productionScheduleRepository.query(filter, pageable);
    }


    @Transactional(rollbackFor = Exception.class)
    public ProductionSchedule saveSchedule(Long planId, ProductionScheduleDto dto) {
        var plan = productionPlanRepository.require(planId);
        var factory = factoryRepository.require(dto.getFactoryId());

        var isNew = dto.getId() == null;
        if (!isNew) {
            var existing = productionScheduleRepository.require(dto.getId());
            AssertionUtils.must(existing.getMaterialRemainderStatus() == ProductionScheduleMaterialRemainStatus.PENDING, "该排产已进入核料流程，不允许修改");
        }
        if (isNew) {
            var existingSchedules = productionScheduleRepository.findByPlanIdAndFactoryId(planId, factory.getId());
            AssertionUtils.must(existingSchedules.isEmpty(), "该生产计划下已存在该工厂的排产记录，不能重复创建");
        }

        var schedule = Optional.ofNullable(dto.getId())
            .flatMap(productionScheduleRepository::findById)
            .orElseGet(() -> ProductionSchedule.create(plan, factory));

        schedule.withPlan(plan)
            .withFactory(factory)
            .withDeliveryDate(dto.getDeliveryDate())
            .withActualCuttingDate(dto.getActualCuttingDate())
            .withMaterialReadyDate(dto.getMaterialReadyDate())
            .withMaterialReleaseDate(dto.getMaterialReleaseDate())
            .withProductionStartDate(dto.getProductionStartDate())
            .withFirstWeekCapacity(dto.getFirstWeekCapacity())
            .withSecondWeekCapacity(dto.getSecondWeekCapacity())
            .withUnitPrice(dto.getUnitPrice(), dto.getCurrency());

        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            var items = new ArrayList<ProductionScheduleItem>();
            for (var itemDto : dto.getItems()) {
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
        }
        productionPlanManager.schedule(schedule);
        return schedule;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(Long id) {
        var schedule = productionScheduleRepository.require(id);
        AssertionUtils.must(schedule.getMaterialRemainderStatus() == ProductionScheduleMaterialRemainStatus.PENDING, "该排产已进入核料流程，不允许删除");
        List<ProductionReport> reports = productionReportRepository.findByScheduleId(id);
        AssertionUtils.must(schedule.getContractStatus() == ProductionScheduleContractStatus.PENDING && reports.isEmpty(), "已签合同或存在日报的排产记录不能删除");
        productionPlanManager.deleteSchedule(schedule);
    }

    @Transactional(readOnly = true)
    public List<ProductionSchedule> listByPlanId(Long planId) {
        return productionScheduleRepository.findByPlanId(planId);
    }

    @Transactional(readOnly = true)
    public Optional<ProductionSchedule> getById(Long id) {
        return productionScheduleRepository.findById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSchedule updateScheduleProductionInfo(Long id, UpdateScheduleProductionInfoCommand command) {
        var schedule = productionScheduleRepository.require(id);
        schedule.withActualCuttingDate(command.getActualCuttingDate());
        schedule.withMaterialReadyDate(command.getMaterialReadyDate());
        schedule.withMaterialReleaseDate(command.getMaterialReleaseDate());
        schedule.withProductionStartDate(command.getProductionStartDate());
        if (command.getFirstWeekCapacity() != null) {
            schedule.withFirstWeekCapacity(command.getFirstWeekCapacity());
        }
        if (command.getSecondWeekCapacity() != null) {
            schedule.withSecondWeekCapacity(command.getSecondWeekCapacity());
        }
        return productionScheduleRepository.save(schedule);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSchedule completeProduction(Long id) {
        var schedule = productionScheduleRepository.require(id);
        AssertionUtils.must(schedule.getMaterialRemainderStatus() == ProductionScheduleMaterialRemainStatus.PENDING, "排产已进入核料流程，不允许操作生产进度");
        schedule.completeProduction();
        return productionScheduleRepository.save(schedule);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSchedule pendingProduction(Long id) {
        var schedule = productionScheduleRepository.require(id);
        AssertionUtils.must(schedule.getMaterialRemainderStatus() == ProductionScheduleMaterialRemainStatus.PENDING, "排产已进入核料流程，不允许操作生产进度");
        schedule.pendingProduction();
        return productionScheduleRepository.save(schedule);
    }

}
