package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.model.dto.ProductionReportDto;
import com.motiveschina.erp.application.model.query.ProductionReportQuery;
import com.motiveschina.erp.application.service.manager.ProductionPlanManager;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.plan.production.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionReportService {

    private final ProductionReportRepository productionReportRepository;
    private final ProductionPlanRepository productionPlanRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final FactoryRepository factoryRepository;
    private final ProductionPlanManager productionPlanManager;

    @Transactional(readOnly = true)
    public Page<ProductionReport> query(ProductionReportQuery query, Pageable pageable) {
        var filter = ProductionReportFilter.builder()
            .planId(query.getPlanId())
            .bulkOrderId(query.getBulkOrderId())
            .contractId(query.getContractId())
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .reportDateFrom(query.getReportDateFrom())
            .reportDateTo(query.getReportDateTo())
            .build();
        return productionReportRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<ProductionReport> list(ProductionReportQuery query, Sort sort) {
        var filter = ProductionReportFilter.builder()
            .planId(query.getPlanId())
            .bulkOrderId(query.getBulkOrderId())
            .contractId(query.getContractId())
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .reportDateFrom(query.getReportDateFrom())
            .reportDateTo(query.getReportDateTo())
            .build();
        return productionReportRepository.query(filter, sort);
    }

    @Transactional(readOnly = true)
    public List<Factory> getAvailableFactories(Long planId) {
        return productionScheduleRepository.findFactoryIdsByPlanId(planId);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionReport save(ProductionReportDto dto) {
        var plan = productionPlanRepository.require(dto.getPlanId());
        var factory = factoryRepository.require(dto.getFactoryId());
        var report = Optional.ofNullable(dto.getId())
            .flatMap(productionReportRepository::findById)
            .orElseGet(() -> productionReportRepository.findByPlanIdAndReportDateAndFactoryId(
                dto.getPlanId(),
                dto.getReportDate(),
                dto.getFactoryId()
            ).orElseGet(() -> ProductionReport.create(dto.getReportDate(), plan, factory)));

        if (dto.getScheduleId() != null) {
            var schedule = productionScheduleRepository.require(dto.getScheduleId());
            report.withSchedule(schedule);
        }

        report.withReportDate(dto.getReportDate())
            .withRemark(dto.getRemark())
            .withMaterialReleaseDate(dto.getMaterialReleaseDate())
            .withProductionStartDate(dto.getProductionStartDate())
            .withProductionTeam(dto.getProductionTeam())
            .withRegisteredCount(dto.getRegisteredCount())
            .withAttendanceCount(dto.getAttendanceCount())
            .withCuttingQuantity(dto.getCuttingQuantity())
            .withOnlineQuantity(dto.getOnlineQuantity())
            .withOfflineQuantity(dto.getOfflineQuantity())
            .withFinishedQuantity(dto.getFinishedQuantity())
            .withIroningQuantity(dto.getIroningQuantity())
            .withPackagingQuantity(dto.getPackagingQuantity());

        var items = new ArrayList<ProductionReportItem>();
        for (var itemDto : CollectionUtil.emptyIfNull(dto.getItems())) {
            plan.findItem(itemDto.getPlanItemId()).
                map(planItem ->
                    Optional.ofNullable(itemDto.getId())
                        .flatMap(id -> report.getItems().stream().filter(i -> i.getId() != null && i.getId().equals(id)).findFirst())
                        .orElseGet(() -> ProductionReportItem.create(planItem, itemDto.getQuantity()))
                        .withQuantity(itemDto.getQuantity())
                        .withDefectiveQuantity(itemDto.getDefectiveQuantity())
                )
                .ifPresent(items::add);
        }
        report.setItems(items);

        productionPlanManager.report(report);

        return report;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var report = productionReportRepository.require(id);
        productionPlanManager.deleteReport(report);
    }

    @Transactional(readOnly = true)
    public Optional<ProductionReport> getById(Long id) {
        return productionReportRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<ProductionReport> listByPlanId(Long planId) {
        return productionReportRepository.findByPlanId(planId);
    }
}
