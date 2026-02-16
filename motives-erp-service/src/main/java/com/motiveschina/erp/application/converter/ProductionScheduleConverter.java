package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionScheduleConverter {

    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionReportRepository productionReportRepository;
    private final FactoryRepository factoryRepository;
    private final CustomerRepository customerRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final ModelMapper modelMapper;

    public ProductionScheduleDto toDto(ProductionSchedule schedule) {
        if (schedule == null) return null;
        var factoryId = schedule.getFactory() != null ? schedule.getFactory().getId() : null;
        var customerId = schedule.getCustomer() != null ? schedule.getCustomer().getId() : null;
        return modelMapper.map(schedule, ProductionScheduleDto.class)
            .setFactory(Optional.ofNullable(factoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrder(Optional.ofNullable(schedule.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setProduced(calculateProduced(schedule.getId()));
    }

    public Optional<ProductionScheduleVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return productionScheduleRepository.findById(id).map(this::toVo);
    }

    public ProductionScheduleVo toVo(ProductionSchedule schedule) {
        if (schedule == null) return null;
        var factoryId = schedule.getFactory() != null ? schedule.getFactory().getId() : null;
        return modelMapper.map(schedule, ProductionScheduleVo.class)
            .setFactory(Optional.ofNullable(factoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setBulkOrder(Optional.ofNullable(schedule.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null));
    }

    private Integer calculateProduced(Long scheduleId) {
        if (scheduleId == null) return 0;
        var reports = productionReportRepository.findByScheduleId(scheduleId);
        if (reports == null || reports.isEmpty()) return 0;
        return reports.stream().mapToInt(report -> report.getOfflineQuantity() != null ? report.getOfflineQuantity() : 0).sum();
    }
}
