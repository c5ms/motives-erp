package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleItemDto;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.domain.production.plan.ProductionSchedule;
import com.motiveschina.erp.domain.production.plan.ProductionScheduleItem;
import com.motiveschina.erp.domain.production.plan.ProductionScheduleRepository;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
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
public class ProductionScheduleConverter {

    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionReportRepository productionReportRepository;

    public Optional<ProductionScheduleDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return productionScheduleRepository.findById(id).map(this::toDto);
    }

    public ProductionScheduleDto toDto(ProductionSchedule schedule) {
        if (schedule == null) {
            return null;
        }
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var produced = calculateProduced(schedule.getId());
        return ProductionScheduleDto.builder()
            .id(schedule.getId())
            .planId(schedule.getPlan() != null ? schedule.getPlan().getId() : null)
            .bulkOrderId(schedule.getBulkOrderId())
            .factoryId(schedule.getFactory() != null ? schedule.getFactory().getId() : null)
            .factory(factoryConverter.toVo(schedule.getFactory() != null ? schedule.getFactory().getId() : null).orElse(null))
            .customerId(schedule.getCustomer() != null ? schedule.getCustomer().getId() : null)
            .customer(customerConverter.toVo(schedule.getCustomer() != null ? schedule.getCustomer().getId() : null).orElse(null))
            .bulkOrder(bulkOrderConverter.toVo(schedule.getBulkOrderId()).orElse(null))
            .quantity(schedule.getQuantity())
            .produced(produced)
            .deliveryDate(schedule.getDeliveryDate())
            .actualCuttingDate(schedule.getActualCuttingDate())
            .materialReadyDate(schedule.getMaterialReadyDate())
            .materialReleaseDate(schedule.getMaterialReleaseDate())
            .productionStartDate(schedule.getProductionStartDate())
            .firstWeekCapacity(schedule.getFirstWeekCapacity())
            .secondWeekCapacity(schedule.getSecondWeekCapacity())
            .unitPrice(schedule.getUnitPrice())
            .currency(schedule.getCurrency())
            .totalAmount(schedule.getTotalAmount())
            .contractId(schedule.getContractId())
            .contractNo(schedule.getContractNo())
            .contractStatus(schedule.getContractStatus())
            .materialRemainderStatus(schedule.getMaterialRemainderStatus())
            .isCompleted(schedule.isCompleted())
            .items(toItemDtos(schedule.getItems()))
            .build();
    }

    private List<ProductionScheduleItemDto> toItemDtos(List<ProductionScheduleItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public ProductionScheduleItemDto toItemDto(ProductionScheduleItem item) {
        if (item == null) {
            return null;
        }
        var productionPlanConverter = SpringUtil.getBean(ProductionPlanConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        return ProductionScheduleItemDto.builder()
            .id(item.getId())
            .scheduleId(item.getSchedule() != null ? item.getSchedule().getId() : null)
            .planItemId(item.getPlanItem() != null ? item.getPlanItem().getId() : null)
            .planItem(productionPlanConverter.toPlanItemVo(item.getPlanItem()))
            .bulkOrderItemId(item.getBulkOrderItemId())
            .bulkOrderItem(bulkOrderConverter.toItemVo(item.getBulkOrderItemId()).orElse(null))
            .quantity(item.getQuantity())
            .build();
    }

    public Optional<ProductionScheduleVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return productionScheduleRepository.findById(id).map(this::toVo);
    }

    public ProductionScheduleVo toVo(ProductionSchedule schedule) {
        if (schedule == null) {
            return null;
        }
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        return ProductionScheduleVo.builder()
            .id(schedule.getId())
            .quantity(schedule.getQuantity())
            .deliveryDate(schedule.getDeliveryDate())
            .actualCuttingDate(schedule.getActualCuttingDate())
            .unitPrice(schedule.getUnitPrice())
            .currency(schedule.getCurrency())
            .totalAmount(schedule.getTotalAmount())
            .factory(factoryConverter.toVo(schedule.getFactory() != null ? schedule.getFactory().getId() : null).orElse(null))
            .bulkOrder(bulkOrderConverter.toVo(schedule.getBulkOrderId()).orElse(null))
            .contractId(schedule.getContractId())
            .contractNo(schedule.getContractNo())
            .build();
    }

    private Integer calculateProduced(Long scheduleId) {
        if (scheduleId == null) {
            return 0;
        }
        var reports = productionReportRepository.findByScheduleId(scheduleId);
        if (reports == null || reports.isEmpty()) {
            return 0;
        }
        return reports.stream()
            .mapToInt(report -> report.getOfflineQuantity() != null ? report.getOfflineQuantity() : 0)
            .sum();
    }
}
