package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.actions.ProductionScheduleAction;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleItemDto;
import com.motiveschina.erp.application.model.vo.SasNptsEmlHeadVo;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleItem;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductionScheduleConverter {

    private final ModelMapper modelMapper;
    private final ProductionContractConverter productionContractConverter;
    private final ActionManager actionManager;

    public ProductionScheduleDto toDto(ProductionSchedule schedule) {
        if (schedule == null) return null;
        var dto = modelMapper.map(schedule, ProductionScheduleDto.class);
        dto.setAction(actionManager.getPermission(schedule, ProductionScheduleAction.class));

        if (schedule.getEmlHead() != null) {
            dto.setEmlHeadId(schedule.getEmlHead().getId());
            var emlVo = new SasNptsEmlHeadVo();
            emlVo.setId(schedule.getEmlHead().getId());
            emlVo.setEmlNo(schedule.getEmlHead().getEmlNo());
            emlVo.setEmlType(schedule.getEmlHead().getEmlType());
            emlVo.setBizopEtpsNm(schedule.getEmlHead().getBizopEtpsNm());
            dto.setEmlHead(emlVo);
        }

        if (schedule.getItems() != null) {
            dto.setItems(schedule.getItems().stream().map(this::toItemDto).toList());
        }

        return dto;
    }

    private ProductionScheduleItemDto toItemDto(ProductionScheduleItem item) {
        var dto = new ProductionScheduleItemDto();
        dto.setId(item.getId());
        dto.setBulkOrderItemId(item.getBulkOrderItem() != null ? item.getBulkOrderItem().getId() : null);
        dto.setScheduleQty(item.getScheduleQty());
        dto.setDeliveredQty(item.getDeliveredQty());
        if (item.getBulkOrderItem() != null) {
            dto.setColor(item.getBulkOrderItem().getColor());
            dto.setSize(item.getBulkOrderItem().getSize());
            dto.setOrderQuantity(item.getBulkOrderItem().getTotalQuantity());
        }
        return dto;
    }

}
