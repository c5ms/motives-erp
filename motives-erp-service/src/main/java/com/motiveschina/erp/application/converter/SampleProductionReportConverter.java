package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleProductionReportDto;
import com.motiveschina.erp.domain.develop.production.SampleProductionReport;
import org.springframework.stereotype.Component;

@Component
public class SampleProductionReportConverter {

    public SampleProductionReportDto toDto(SampleProductionReport report) {
        if (report == null) return null;
        var dto = BeanUtil.copyProperties(report, SampleProductionReportDto.class);
        if (report.getSchedule() != null) {
            dto.setSampleProductionScheduleId(report.getSchedule().getId());
        }
        return dto;
    }
}
