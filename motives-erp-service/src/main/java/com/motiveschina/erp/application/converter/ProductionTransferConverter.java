package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionTransferDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.transfer.ProductionTransfer;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductionTransferConverter {

    private final ModelMapper modelMapper;

    public ProductionTransferDto toQueryResult(ProductionTransfer entity) {
        if (entity == null) return null;
        var dto = new ProductionTransferDto();
        dto.setId(entity.getId());
        dto.setNo(entity.getNo() != null ? entity.getNo().toString() : null);
        dto.setFromScheduleId(Optional.ofNullable(entity.getFromSchedule()).map(ProductionSchedule::getId).orElse(null));
        dto.setToScheduleId(Optional.ofNullable(entity.getToSchedule()).map(ProductionSchedule::getId).orElse(null));
        dto.setBulkOrderId(Optional.ofNullable(entity.getBulkOrder()).map(b -> b.getId()).orElse(null));
        dto.setCustomerId(Optional.ofNullable(entity.getCustomer()).map(c -> c.getId()).orElse(null));
        dto.setStyleId(Optional.ofNullable(entity.getStyle()).map(s -> s.getId()).orElse(null));
        dto.setFromFactoryId(Optional.ofNullable(entity.getFromFactory()).map(f -> f.getId()).orElse(null));
        dto.setToFactoryId(Optional.ofNullable(entity.getToFactory()).map(f -> f.getId()).orElse(null));
        dto.setTransferMode(entity.getTransferMode());
        dto.setTransferReason(entity.getTransferReason());
        dto.setDeliveryDate(entity.getDeliveryDate());
        dto.setUnitPrice(entity.getUnitPrice());
        dto.setCurrency(entity.getCurrency());
        dto.setEmlHeadId(Optional.ofNullable(entity.getEmlHead()).map(e -> e.getId()).orElse(null));
        dto.setExtraTransferAmount(entity.getExtraTransferAmount());
        dto.setStatus(entity.getStatus());
        var fromSchedule = entity.getFromSchedule();
        if (fromSchedule != null) {
            var scheduleVo = modelMapper.map(fromSchedule, ProductionScheduleVo.class);
            scheduleVo.setQuantity(fromSchedule.getScheduleQty());
            dto.setFromSchedule(scheduleVo);
        }
        var toSchedule = entity.getToSchedule();
        if (toSchedule != null) {
            var toScheduleVo = modelMapper.map(toSchedule, ProductionScheduleVo.class);
            toScheduleVo.setQuantity(toSchedule.getScheduleQty());
            dto.setToSchedule(toScheduleVo);
        }
        if (entity.getBulkOrder() != null) {
            dto.setBulkOrder(modelMapper.map(entity.getBulkOrder(), BulkOrderVo.class));
        }
        if (entity.getStyle() != null) {
            dto.setStyle(modelMapper.map(entity.getStyle(), StyleVo.class));
        }
        if (entity.getFromFactory() != null) {
            dto.setFromFactory(modelMapper.map(entity.getFromFactory(), FactoryVo.class));
        }
        if (entity.getToFactory() != null) {
            dto.setToFactory(modelMapper.map(entity.getToFactory(), FactoryVo.class));
        }
        return dto;
    }

    public ProductionTransferDto toDto(ProductionTransfer entity) {
        if (entity == null) return null;
        var dto = toQueryResult(entity);
        var fromSchedule = entity.getFromSchedule();
        if (fromSchedule != null) {
            var scheduleVo = modelMapper.map(fromSchedule, ProductionScheduleVo.class);
            scheduleVo.setQuantity(fromSchedule.getScheduleQty());
            dto.setFromSchedule(scheduleVo);
        }
        var toSchedule = entity.getToSchedule();
        if (toSchedule != null) {
            var toScheduleVo = modelMapper.map(toSchedule, ProductionScheduleVo.class);
            toScheduleVo.setQuantity(toSchedule.getScheduleQty());
            dto.setToSchedule(toScheduleVo);
        }
        if (entity.getBulkOrder() != null) {
            dto.setBulkOrder(modelMapper.map(entity.getBulkOrder(), BulkOrderVo.class));
        }
        if (entity.getCustomer() != null) {
            dto.setCustomer(modelMapper.map(entity.getCustomer(), CustomerVo.class));
        }
        if (entity.getStyle() != null) {
            dto.setStyle(modelMapper.map(entity.getStyle(), StyleVo.class));
        }
        if (entity.getFromFactory() != null) {
            dto.setFromFactory(modelMapper.map(entity.getFromFactory(), FactoryVo.class));
        }
        if (entity.getToFactory() != null) {
            dto.setToFactory(modelMapper.map(entity.getToFactory(), FactoryVo.class));
        }
        if (entity.getEmlHead() != null) {
            var emlVo = new SasNptsEmlHeadVo();
            emlVo.setId(entity.getEmlHead().getId());
            emlVo.setEmlNo(entity.getEmlHead().getEmlNo());
            emlVo.setEmlType(entity.getEmlHead().getEmlType());
            emlVo.setBizopEtpsNm(entity.getEmlHead().getBizopEtpsNm());
            dto.setEmlHead(emlVo);
        }
        return dto;
    }
}
