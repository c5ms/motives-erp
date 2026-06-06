package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.BulkOrderItemDto;
import com.motiveschina.erp.application.model.dto.BulkOrderScheduleSummaryDto;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.application.model.vo.VasBomVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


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
        var dto = BeanUtil.copyProperties(bulkOrder, BulkOrderDto.class, BulkOrder.Fields.items);
        dto.setAction(actionManager.getPermission(bulkOrder));
        this.enrichId(bulkOrder, dto);
        this.enrichScheduleSummary(bulkOrder, dto);
        
        // 显式处理 items，触发懒加载并转换为 DTO 列表
        if (bulkOrder.getItems() != null) {
            dto.setItems(bulkOrder.getItems().stream()
                .map(this::toDto)
                .collect(Collectors.toList()));
        }
        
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
        dto.setStyle(Optional.ofNullable(bulkOrder.getStyle()).map(s -> modelMapper.map(s, com.motiveschina.erp.application.model.vo.StyleVo.class)).orElse(null));
    }

    private void enrichScheduleSummary(BulkOrder bulkOrder, BulkOrderDto dto) {
        productionScheduleRepository.findByBulkOrderId(bulkOrder.getId())
            .ifPresent(schedule -> {
                // 规则：将排产信息转换为 VO
                dto.setProductionSchedule(modelMapper.map(schedule, ProductionScheduleVo.class));
                dto.setProductionScheduleId(schedule.getId());

                var summary = new BulkOrderScheduleSummaryDto();
                summary.setTotalScheduleQty(schedule.getScheduleQty() != null ? schedule.getScheduleQty() : 0);
                summary.setTotalProducedQty(schedule.getProducedQty() != null ? schedule.getProducedQty() : 0);
                summary.setTotalDeliveredQty(schedule.getDeliveredQty() != null ? schedule.getDeliveredQty() : 0);
                if (schedule.getFactory() != null) {
                    var fs = new BulkOrderScheduleSummaryDto.FactorySummaryDto();
                    fs.setFactoryId(schedule.getFactory().getId());
                    fs.setFactoryName(schedule.getFactory().getShortName());
                    fs.setScheduleQty(schedule.getScheduleQty());
                    fs.setStatus(schedule.getStatus().name());
                    summary.setFactories(List.of(fs));
                }
                dto.setScheduleSummary(summary);
            });
    }

}

