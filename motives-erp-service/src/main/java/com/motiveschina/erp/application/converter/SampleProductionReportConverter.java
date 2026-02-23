package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SampleProductionReportDto;
import com.motiveschina.erp.domain.develop.production.SampleProductionReport;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor

public class SampleProductionReportConverter {

    private final ModelMapper modelMapper;

    public SampleProductionReportDto toDto(SampleProductionReport report) {
        if (report == null) return null;
        var dto = modelMapper.map(report, SampleProductionReportDto.class);
        if (report.getSchedule() != null) {
            dto.setSampleProductionScheduleId(report.getSchedule().getId());
        }
        return dto;
    }
}
