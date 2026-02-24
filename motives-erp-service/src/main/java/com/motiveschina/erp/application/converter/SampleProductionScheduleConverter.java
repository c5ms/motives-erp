package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SampleProductionReportDto;
import com.motiveschina.erp.application.model.dto.SampleProductionScheduleDto;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.SampleOrderVo;
import com.motiveschina.erp.domain.develop.production.SampleProductionSchedule;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SampleProductionScheduleConverter {

    private final ModelMapper modelMapper;

    public SampleProductionScheduleDto toDto(SampleProductionSchedule schedule) {
        if (schedule == null) return null;
        var dto = modelMapper.map(schedule, SampleProductionScheduleDto.class);
        if (schedule.getSampleOrder() != null) {
            var order = schedule.getSampleOrder();
            dto.setSampleOrderId(order.getId());
            dto.setSampleOrder(modelMapper.map(order, SampleOrderVo.class));
            dto.setProducedQuantity(schedule.getProducedQuantity() != null ? schedule.getProducedQuantity() : 0);
        }
        if (schedule.getFactory() != null) {
            dto.setFactoryId(schedule.getFactory().getId());
            dto.setFactory(modelMapper.map(schedule.getFactory(), FactoryVo.class));
        }
        if (schedule.getReports() != null) {
            dto.setReports(schedule.getReports().stream()
                .map(report -> modelMapper.map(report, SampleProductionReportDto.class))
                .collect(Collectors.toList()));
        }
        return dto;
    }
}
