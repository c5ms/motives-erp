package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.ProductionReportDto;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import org.springframework.stereotype.Component;

@Component
public class ProductionReportConverter {

    public ProductionReportDto toDto(ProductionReport report) {
        if (report == null) return null;
        return BeanUtil.copyProperties(report, ProductionReportDto.class);
    }

}
