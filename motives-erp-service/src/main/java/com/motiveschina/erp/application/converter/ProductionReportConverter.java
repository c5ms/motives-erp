package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionReportDto;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductionReportConverter {

    private final ModelMapper modelMapper;

    public ProductionReportDto toDto(ProductionReport report) {
        if (report == null) return null;
        return modelMapper.map(report, ProductionReportDto.class);
    }

}
