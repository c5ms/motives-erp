package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionReportDto;
import com.motiveschina.erp.application.model.dto.ProductionReportItemDto;
import com.motiveschina.erp.application.model.vo.ProductionPlanVo;
import com.motiveschina.erp.domain.plan.production.ProductionPlan;
import com.motiveschina.erp.domain.plan.production.ProductionReport;
import com.motiveschina.erp.domain.plan.production.ProductionReportItem;
import com.motiveschina.erp.domain.plan.production.ProductionReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
            .remark(report.getRemark())
            .quantity(report.getQuantity())
            .defectiveQuantity(report.getDefectiveQuantity())
            .materialReleaseDate(report.getMaterialReleaseDate())
            .productionStartDate(report.getProductionStartDate())
            .productionTeam(report.getProductionTeam())
            .registeredCount(report.getRegisteredCount())
            .attendanceCount(report.getAttendanceCount())
            .cuttingQuantity(report.getCuttingQuantity())
            .onlineQuantity(report.getOnlineQuantity())
            .offlineQuantity(report.getOfflineQuantity())
            .finishedQuantity(report.getFinishedQuantity())
            .ironingQuantity(report.getIroningQuantity())
            .packagingQuantity(report.getPackagingQuantity())
            .items(toItemDtos(report.getItems()))
            .build();
    }

    private List<ProductionReportItemDto> toItemDtos(List<ProductionReportItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public ProductionReportItemDto toItemDto(ProductionReportItem item) {
        if (item == null) {
            return null;
        }
        var productionPlanConverter = SpringUtil.getBean(ProductionPlanConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        return ProductionReportItemDto.builder()
            .id(item.getId())
            .reportId(item.getReport() != null ? item.getReport().getId() : null)
            .planItemId(item.getPlanItem() != null ? item.getPlanItem().getId() : null)
            .planItem(productionPlanConverter.toPlanItemVo(item.getPlanItem()))
            .bulkOrderItemId(item.getBulkOrderItemId())
            .bulkOrderItem(bulkOrderConverter.toItemVo(item.getBulkOrderItemId()).orElse(null))
            .quantity(item.getQuantity())
            .defectiveQuantity(item.getDefectiveQuantity())
            .build();
    }

    private ProductionPlanVo toPlanVo(ProductionPlan plan) {
        if (plan == null) {
            return null;
        }
        return ProductionPlanVo.builder()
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
