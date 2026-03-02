package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.FactoryConverter;
import com.motiveschina.erp.application.converter.ProductionReportConverter;
import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.application.model.dto.ProductionReportDto;
import com.motiveschina.erp.application.model.query.ProductionReportQuery;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.request.ProductionRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionReportService {

    private final ProductionReportRepository productionReportRepository;
    private final ProductionRequestRepository productionRequestRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final FactoryRepository factoryRepository;
    private final StyleRepository styleRepository;
    private final ProductionManager productionManager;
    private final ProductionReportConverter productionReportConverter;
    private final FactoryConverter factoryConverter;

    @Transactional(readOnly = true)
    public Page<ProductionReportDto> query(ProductionReportQuery query, Pageable pageable) {
        var page = productionReportRepository.findAll(buildReportSpec(query), pageable);
        return page.map(productionReportConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<ProductionReportDto> list(ProductionReportQuery query, Sort sort) {
        return productionReportRepository.findAll(buildReportSpec(query), sort).stream()
            .map(productionReportConverter::toDto)
            .toList();
    }

    private org.springframework.data.jpa.domain.Specification<ProductionReport> buildReportSpec(ProductionReportQuery query) {
        return Specifications.query(ProductionReport.class)
            .and(Objects.nonNull(query.getPlanId()), (root, q, b) -> b.equal(root.get(ProductionReport.Fields.plan).get("id"), query.getPlanId()))
            .and(Objects.nonNull(query.getBulkOrderId()), (root, q, b) -> b.equal(root.get(ProductionReport.Fields.bulkOrderId), query.getBulkOrderId()))
            .and(Objects.nonNull(query.getContractId()), (root, q, b) -> b.equal(root.get(ProductionReport.Fields.contractId), query.getContractId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(ProductionReport.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getReportDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(ProductionReport.Fields.reportDate), query.getReportDateFrom()))
            .and(Objects.nonNull(query.getReportDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(ProductionReport.Fields.reportDate), query.getReportDateTo()))
            .getSpec();
    }

    @Transactional(readOnly = true)
    public List<FactoryDto> getAvailableFactories(Long planId) {
        return productionScheduleRepository.findFactoryIdsByRequestId(planId).stream()
            .map(factoryConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionReportDto save(ProductionReportDto dto) {
        var plan = productionRequestRepository.require(dto.getPlanId());
        var factory = factoryRepository.require(dto.getFactoryId());
        var schedule = productionScheduleRepository.require(dto.getScheduleId());
        ProductionReport report;
        if (dto.getId() != null) {
            report = productionReportRepository.require(dto.getId());
        } else {
            var existingReport = productionReportRepository.findByPlanIdAndReportDateAndFactoryIdAndScheduleId(
                dto.getPlanId(),
                dto.getReportDate(),
                dto.getFactoryId(),
                dto.getScheduleId()
            );
            AssertionUtils.mustNot(existingReport.isPresent(), "当前日期日报数据已存在，请调整日报日期");
            report = ProductionReport.create(dto.getReportDate(), plan, factory, schedule);
            report.withStyle(plan.getStyle());
            if (plan.getStyle() != null) {
                report.withStyle(plan.getStyle());
            }
        }

        report.withReportDate(dto.getReportDate())
            .withColor(dto.getColor())
            .withRemark(dto.getRemark())
            .withMaterialReleaseDate(dto.getMaterialReleaseDate())
            .withProductionStartDate(dto.getProductionStartDate())
            .withProductionTeam(dto.getProductionTeam())
            .withRegisteredCount(dto.getRegisteredCount())
            .withAttendanceCount(dto.getAttendanceCount())
            .withCuttingQuantity(dto.getCuttingQuantity())
            .withOnlineQuantity(dto.getOnlineQuantity())
            .withOfflineQuantity(dto.getOfflineQuantity())
            .withIroningQuantity(dto.getIroningQuantity())
            .withPackagingQuantity(dto.getPackagingQuantity());

        productionManager.report(report);

        return productionReportConverter.toDto(report);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var report = productionReportRepository.require(id);
        productionManager.deleteReport(report);
    }

    @Transactional(readOnly = true)
    public Optional<ProductionReportDto> getById(Long id) {
        return productionReportRepository.findById(id).map(productionReportConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<ProductionReportDto> listByPlanId(Long planId) {
        return productionReportRepository.findByPlanId(planId).stream()
            .map(productionReportConverter::toDto)
            .toList();
    }
}
