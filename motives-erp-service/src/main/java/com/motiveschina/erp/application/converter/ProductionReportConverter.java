package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionReportDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductionReportConverter {

    private final ModelMapper modelMapper;

    public ProductionReportDto toDto(ProductionReport report) {
        if (report == null) return null;
        var schedule = report.getSchedule();
        return modelMapper.map(report, ProductionReportDto.class)
            .setSchedule(Optional.ofNullable(schedule).map(sch -> modelMapper.map(sch, ProductionScheduleVo.class)).orElse(null))
            .setBulkOrder(Optional.ofNullable(report.getBulkOrder()).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setCustomer(Optional.ofNullable(report.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setFactory(Optional.ofNullable(report.getFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setFactoryId(report.getFactory() != null ? report.getFactory().getId() : null)
            .setCustomerId(report.getCustomer() != null ? report.getCustomer().getId() : null)
            .setStyleId(report.getStyle() != null ? report.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(report.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null));
    }

}
