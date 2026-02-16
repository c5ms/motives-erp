package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ProductionReportDto;
import com.motiveschina.erp.application.model.query.ProductionReportQuery;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.request.ProductionRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import org.apache.commons.lang3.StringUtils;
import lombok.RequiredArgsConstructor;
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
    private final ProductionManager productionManager;

    @Transactional(readOnly = true)
    public Page<ProductionReport> query(ProductionReportQuery query, Pageable pageable) {
        return productionReportRepository.findAll(buildReportSpec(query), pageable);
    }

    @Transactional(readOnly = true)
    public List<ProductionReport> list(ProductionReportQuery query, Sort sort) {
        return productionReportRepository.findAll(buildReportSpec(query), sort);
    }

    private org.springframework.data.jpa.domain.Specification<ProductionReport> buildReportSpec(ProductionReportQuery query) {
        return Specifications.query(ProductionReport.class)
            .and(Objects.nonNull(query.getPlanId()), (root, q, b) -> b.equal(root.get(ProductionReport.Fields.plan).get("id"), query.getPlanId()))
            .and(Objects.nonNull(query.getBulkOrderId()), (root, q, b) -> b.equal(root.get(ProductionReport.Fields.bulkOrderId), query.getBulkOrderId()))
            .and(Objects.nonNull(query.getContractId()), (root, q, b) -> b.equal(root.get(ProductionReport.Fields.contractId), query.getContractId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(ProductionReport.Fields.customer).get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getStyleNo()), (root, q, b) -> b.equal(root.get(ProductionReport.Fields.styleNo), query.getStyleNo()))
            .and(Objects.nonNull(query.getReportDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(ProductionReport.Fields.reportDate), query.getReportDateFrom()))
            .and(Objects.nonNull(query.getReportDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(ProductionReport.Fields.reportDate), query.getReportDateTo()))
            .getSpec();
    }

    @Transactional(readOnly = true)
    public List<Factory> getAvailableFactories(Long planId) {
        return productionScheduleRepository.findFactoryIdsByRequestId(planId);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionReport save(ProductionReportDto dto) {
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

        return report;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var report = productionReportRepository.require(id);
        productionManager.deleteReport(report);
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
