package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnItemDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnItem;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductionMaterialReturnConverter {

    private final BulkOrderRepository bulkOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionReportRepository productionReportRepository;
    private final ModelMapper modelMapper;

    public ProductionMaterialReturnDto toDto(ProductionMaterialReturn returnDoc) {
        if (returnDoc == null) return null;
        var dto = new ProductionMaterialReturnDto()
            .setId(returnDoc.getId())
            .setVersion(returnDoc.getVersion())
            .setNo(returnDoc.getNo())
            .setFactoryId(returnDoc.getFactory() != null ? returnDoc.getFactory().getId() : null)
            .setFactory(Optional.ofNullable(returnDoc.getFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setCustomerId(returnDoc.getCustomer() != null ? returnDoc.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(returnDoc.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrderId(returnDoc.getBulkOrderId())
            .setBulkOrder(Optional.ofNullable(returnDoc.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setItems(toItemDtos(returnDoc.getItems()))
            .setCreateAt(returnDoc.getCreateAt())
            .setUpdateAt(returnDoc.getUpdateAt());
        
        if (returnDoc.getProductionScheduleId() != null) {
            var schedule = productionScheduleRepository.findById(returnDoc.getProductionScheduleId()).orElse(null);
            if (schedule != null) {
                var scheduleVo = modelMapper.map(schedule, ProductionScheduleVo.class);
                var producedQty = productionReportRepository.findByScheduleId(schedule.getId()).stream()
                    .mapToInt(r -> r.getPackagingQuantity() != null ? r.getPackagingQuantity() : 0)
                    .sum();
                scheduleVo.setProducedQty(producedQty);
                dto.setProductionSchedule(scheduleVo);
            }
        }
        return dto;
    }

    private List<ProductionMaterialReturnItemDto> toItemDtos(List<ProductionMaterialReturnItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    private ProductionMaterialReturnItemDto toItemDto(ProductionMaterialReturnItem item) {
        return new ProductionMaterialReturnItemDto()
            .setId(item.getId())
            .setInventoryId(item.getInventoryId())
            .setMaterialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .setMaterial(Optional.ofNullable(item.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setReceivedQty(item.getReceivedQty())
            .setExpectedConsumeQty(item.getExpectedConsumeQty())
            .setExpectedRemainQty(item.getExpectedRemainQty())
            .setActualRemainQty(item.getActualRemainQty())
            .setActualConsumeQty(item.getActualConsumeQty())
            .setBusinessRemark(item.getBusinessRemark())
            .setFactoryRemark(item.getFactoryRemark());
    }
}
