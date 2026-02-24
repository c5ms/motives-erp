package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductionScheduleConverter {

    private final ProductionReportRepository productionReportRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final ModelMapper modelMapper;

    public ProductionScheduleDto toDto(ProductionSchedule schedule) {
        if (schedule == null) return null;
        return modelMapper.map(schedule, ProductionScheduleDto.class)
            .setFactoryId(schedule.getFactory() != null ? schedule.getFactory().getId() : null)
            .setFactory(Optional.ofNullable(schedule.getFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setCustomerId(schedule.getCustomer() != null ? schedule.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(schedule.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrderId(schedule.getBulkOrderId())
            .setBulkOrder(Optional.ofNullable(schedule.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setProduced(calculateProduced(schedule.getId()));
    }


    private Integer calculateProduced(Long scheduleId) {
        if (scheduleId == null) return 0;
        var reports = productionReportRepository.findByScheduleId(scheduleId);
        if (reports == null || reports.isEmpty()) return 0;
        return reports.stream().mapToInt(report -> report.getOfflineQuantity() != null ? report.getOfflineQuantity() : 0).sum();
    }
}
