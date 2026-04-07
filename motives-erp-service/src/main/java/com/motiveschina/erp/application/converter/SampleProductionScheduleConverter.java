package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleProductionReportDto;
import com.motiveschina.erp.application.model.dto.SampleProductionScheduleDto;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.SampleOrderVo;
import com.motiveschina.erp.domain.develop.production.SampleProductionSchedule;
import org.springframework.stereotype.Component;

@Component
public class SampleProductionScheduleConverter {

    public SampleProductionScheduleDto toDto(SampleProductionSchedule schedule) {
        if (schedule == null) return null;
        var dto = BeanUtil.copyProperties(schedule, SampleProductionScheduleDto.class);
        if (schedule.getSampleOrder() != null) {
            var order = schedule.getSampleOrder();
            dto.setSampleOrderId(order.getId());
            dto.setSampleOrder(BeanUtil.copyProperties(order, SampleOrderVo.class));
            dto.setProducedQuantity(schedule.getProducedQuantity() != null ? schedule.getProducedQuantity() : 0);
        }
        if (schedule.getFactory() != null) {
            dto.setFactoryId(schedule.getFactory().getId());
            dto.setFactory(BeanUtil.copyProperties(schedule.getFactory(), FactoryVo.class));
        }
        if (schedule.getReports() != null) {
            dto.setReports(schedule.getReports().stream()
                .map(report -> BeanUtil.copyProperties(report, SampleProductionReportDto.class))
                .toList());
        }
        return dto;
    }
}
