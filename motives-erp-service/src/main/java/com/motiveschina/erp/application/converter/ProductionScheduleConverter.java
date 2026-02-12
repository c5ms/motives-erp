package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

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
            .requestId(schedule.getRequest() != null ? schedule.getRequest().getId() : null)
            .bulkOrderId(schedule.getBulkOrderId())
            .factoryId(schedule.getFactory() != null ? schedule.getFactory().getId() : null)
            .factory(factoryConverter.toVo(schedule.getFactory() != null ? schedule.getFactory().getId() : null).orElse(null))
            .customerId(schedule.getCustomer() != null ? schedule.getCustomer().getId() : null)
            .customer(customerConverter.toVo(schedule.getCustomer() != null ? schedule.getCustomer().getId() : null).orElse(null))
            .bulkOrder(bulkOrderConverter.toVo(schedule.getBulkOrderId()).orElse(null))
            .quantity(schedule.getQuantity())
            .deliveredQty(schedule.getDeliveredQty())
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
            .stockStatus(schedule.getStockStatus())
            .isCompleted(schedule.isCompleted())
            .isDelivered(schedule.isDelivered())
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
            .deliveredQty(schedule.getDeliveredQty())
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
