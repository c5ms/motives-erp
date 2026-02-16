package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionReportDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionRequestVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.report.ProductionReport;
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
public class ProductionReportConverter {

    private final BulkOrderRepository bulkOrderRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ModelMapper modelMapper;

    public ProductionReportDto toDto(ProductionReport report) {
        if (report == null) return null;
        var plan = report.getPlan();
        var schedule = report.getSchedule();
        var customerId = report.getCustomer() != null ? report.getCustomer().getId() : null;
        var factoryId = report.getFactory() != null ? report.getFactory().getId() : null;
        return modelMapper.map(report, ProductionReportDto.class)
            .setPlan(toPlanVo(plan))
            .setSchedule(Optional.ofNullable(schedule).map(s -> s.getId()).flatMap(productionScheduleRepository::findById).map(sch -> modelMapper.map(sch, ProductionScheduleVo.class)).orElse(null))
            .setBulkOrder(Optional.ofNullable(report.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setFactory(Optional.ofNullable(factoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
    }

    private ProductionRequestVo toPlanVo(com.motiveschina.erp.domain.production.request.ProductionRequest plan) {
        if (plan == null) return null;
        var qty = plan.getQuantity();
        return modelMapper.map(plan, ProductionRequestVo.class)
            .setDemand(qty != null ? qty.getDemand() : null)
            .setScheduled(qty != null ? qty.getScheduled() : null)
            .setProduced(qty != null ? qty.getProduced() : null);
    }
}
