package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionReportDto;
import com.motiveschina.erp.application.model.vo.ProductionRequestVo;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.request.ProductionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionReportConverter {

    private final ProductionReportRepository productionReportRepository;

    public Optional<ProductionReportDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return productionReportRepository.findById(id).map(this::toDto);
    }

    public ProductionReportDto toDto(ProductionReport report) {
        if (report == null) {
            return null;
        }
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var factoryConverter = SpringUtil.getBean(com.motiveschina.erp.application.converter.FactoryConverter.class);
        var productionScheduleConverter = SpringUtil.getBean(ProductionScheduleConverter.class);
        return ProductionReportDto.builder()
            .id(report.getId())
            .reportDate(report.getReportDate())
            .planId(report.getPlan() != null ? report.getPlan().getId() : null)
            .plan(toPlanVo(report.getPlan()))
            .scheduleId(report.getSchedule() != null ? report.getSchedule().getId() : null)
            .schedule(productionScheduleConverter.toVo(report.getSchedule() != null ? report.getSchedule().getId() : null).orElse(null))
            .bulkOrderId(report.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(report.getBulkOrderId()).orElse(null))
            .contractId(report.getContractId())
            .customerId(report.getCustomer() != null ? report.getCustomer().getId() : null)
            .customer(customerConverter.toVo(report.getCustomer() != null ? report.getCustomer().getId() : null).orElse(null))
            .factoryId(report.getFactory() != null ? report.getFactory().getId() : null)
            .factory(factoryConverter.toVo(report.getFactory() != null ? report.getFactory().getId() : null).orElse(null))
            .styleNo(report.getStyleNo())
            .color(report.getColor())
            .remark(report.getRemark())
            .materialReleaseDate(report.getMaterialReleaseDate())
            .productionStartDate(report.getProductionStartDate())
            .productionTeam(report.getProductionTeam())
            .registeredCount(report.getRegisteredCount())
            .attendanceCount(report.getAttendanceCount())
            .cuttingQuantity(report.getCuttingQuantity())
            .onlineQuantity(report.getOnlineQuantity())
            .offlineQuantity(report.getOfflineQuantity())
            .ironingQuantity(report.getIroningQuantity())
            .packagingQuantity(report.getPackagingQuantity())
            .build();
    }

    private ProductionRequestVo toPlanVo(ProductionRequest plan) {
        if (plan == null) {
            return null;
        }
        return ProductionRequestVo.builder()
            .id(plan.getId())
            .bulkOrderId(plan.getBulkOrderId())
            .customerId(plan.getCustomer() != null ? plan.getCustomer().getId() : null)
            .styleNo(plan.getStyleNo())
            .scheduleCompleted(plan.getScheduleCompleted())
            .productionCompleted(plan.getProductionCompleted())
            .demand(plan.getQuantity() != null ? plan.getQuantity().getDemand() : null)
            .scheduled(plan.getQuantity() != null ? plan.getQuantity().getScheduled() : null)
            .produced(plan.getQuantity() != null ? plan.getQuantity().getProduced() : null)
            .build();
    }
}
