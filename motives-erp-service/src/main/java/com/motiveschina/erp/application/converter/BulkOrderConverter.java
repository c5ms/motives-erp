package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.BulkOrderItemDto;
import com.motiveschina.erp.application.model.dto.BulkOrderScheduleSummaryDto;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.VasBomVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;


@Component
@RequiredArgsConstructor
public class BulkOrderConverter {

    private final ActionManager actionManager;
    private final ModelMapper modelMapper;
    private final ProductionScheduleRepository productionScheduleRepository;

    public BulkOrderDto toQueryResult(BulkOrder bulkOrder) {
        if (bulkOrder == null) return null;
        var dto = BeanUtil.copyProperties(bulkOrder, BulkOrderDto.class, BulkOrder.Fields.items);
        dto.setAction(actionManager.getPermission(bulkOrder));
        this.enrichId(bulkOrder, dto);
        this.enrichScheduleSummary(bulkOrder, dto);
        return dto;
    }

    public BulkOrderDto toDto(BulkOrder bulkOrder) {
        if (bulkOrder == null) return null;
        var dto = BeanUtil.copyProperties(bulkOrder, BulkOrderDto.class);
        dto.setAction(actionManager.getPermission(bulkOrder));
        this.enrichId(bulkOrder, dto);
        this.enrichScheduleSummary(bulkOrder, dto);
        return dto;
    }

    public BulkOrderItemDto toDto(BulkOrderItem item) {
        if (item == null) return null;
        return BeanUtil.copyProperties(item, BulkOrderItemDto.class);
    }

    private void enrichId(BulkOrder bulkOrder, BulkOrderDto dto) {
        dto.setCustomerId(bulkOrder.getCustomer() != null ? bulkOrder.getCustomer().getId() : null);
        dto.setBomId(bulkOrder.getBom() != null ? bulkOrder.getBom().getId() : null);
        dto.setVasBomId(bulkOrder.getVasBom() != null ? bulkOrder.getVasBom().getId() : null);
        dto.setVasBom(Optional.ofNullable(bulkOrder.getVasBom()).map(v -> modelMapper.map(v, VasBomVo.class)).orElse(null));
        dto.setTakingFactoryId(bulkOrder.getTakingFactory() != null ? bulkOrder.getTakingFactory().getId() : null);
        dto.setTakingFactory(Optional.ofNullable(bulkOrder.getTakingFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
        dto.setQuotationId(bulkOrder.getQuotation() != null ? bulkOrder.getQuotation().getId() : null);
        dto.setStyleId(bulkOrder.getStyle() != null ? bulkOrder.getStyle().getId() : null);
    }

    private void enrichScheduleSummary(BulkOrder bulkOrder, BulkOrderDto dto) {
        var schedules = productionScheduleRepository.findByBulkOrderId(bulkOrder.getId());
        if (schedules.isEmpty()) {
            return;
        }
        var summary = new BulkOrderScheduleSummaryDto();
        summary.setTotalScheduleQty(schedules.stream()
            .mapToInt(s -> s.getScheduleQty() != null ? s.getScheduleQty() : 0)
            .sum());
        summary.setTotalProducedQty(schedules.stream()
            .mapToInt(s -> s.getProducedQty() != null ? s.getProducedQty() : 0)
            .sum());
        summary.setTotalDeliveredQty(schedules.stream()
            .mapToInt(s -> s.getDeliveredQty() != null ? s.getDeliveredQty() : 0)
            .sum());
        summary.setFactories(schedules.stream()
            .filter(s -> s.getFactory() != null)
            .map(s -> {
                var fs = new BulkOrderScheduleSummaryDto.FactorySummaryDto();
                fs.setFactoryId(s.getFactory().getId());
                fs.setFactoryName(s.getFactory().getShortName());
                fs.setScheduleQty(s.getScheduleQty());
                fs.setStatus(s.getStatus().name());
                return fs;
            })
            .toList());
        dto.setScheduleSummary(summary);
    }

}

