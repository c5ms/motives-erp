package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductionScheduleConverter {

    private final ModelMapper modelMapper;
    private final BulkOrderRepository bulkOrderRepository;
    private final ProductionContractConverter productionContractConverter;

    public ProductionScheduleDto toDto(ProductionSchedule schedule) {
        if (schedule == null) return null;
        var dto = modelMapper.map(schedule, ProductionScheduleDto.class)
            .setBulkOrder(Optional.ofNullable(schedule.getBulkOrder()).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setStyleId(Optional.ofNullable(schedule.getStyle()).map(s -> s.getId()).orElse(null))
            .setStyle(Optional.ofNullable(schedule.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null))
            .setFees(schedule.getFees() != null ? schedule.getFees().stream().map(productionContractConverter::toDto).toList() : null);
        
        var extraAmount = schedule.getFees() != null ? schedule.getFees().stream()
            .map(fee -> fee.getAmount())
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;
        dto.setExtraAmount(extraAmount);
        
        return dto;
    }

}
