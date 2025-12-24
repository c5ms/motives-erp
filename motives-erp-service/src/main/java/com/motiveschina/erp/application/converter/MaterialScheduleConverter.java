package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialScheduleDto;
import com.motiveschina.erp.application.model.dto.MaterialScheduleItemDto;
import com.motiveschina.erp.domain.plan.materialv2.MaterialSchedule;
import com.motiveschina.erp.domain.plan.materialv2.MaterialScheduleItem;
import com.motiveschina.erp.domain.plan.materialv2.MaterialScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialScheduleConverter {

    private final MaterialScheduleRepository materialScheduleRepository;

    public Optional<MaterialScheduleDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialScheduleRepository.findById(id).map(this::toDto);
    }

    public MaterialScheduleDto toDto(MaterialSchedule schedule) {
        if (schedule == null) {
            return null;
        }
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        var materialPlanConverterV2 = SpringUtil.getBean(MaterialPlanConverterV2.class);
        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);
        return MaterialScheduleDto.builder()
            .id(schedule.getId())
            .planId(schedule.getPlan() != null ? schedule.getPlan().getId() : null)
            .salesOrderId(schedule.getSalesOrderId())
            .supplierId(schedule.getSupplier() != null ? schedule.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(schedule.getSupplier() != null ? schedule.getSupplier().getId() : null).orElse(null))
            .salesOrder(salesOrderConverter.toVo(schedule.getSalesOrderId()).orElse(null))
            .quantity(schedule.getQuantity())
            .deliveryDate(schedule.getDeliveryDate())
            .unitPrice(schedule.getUnitPrice())
            .currency(schedule.getCurrency())
            .supplierMaterialId(schedule.getSupplierMaterial() != null ? schedule.getSupplierMaterial().getId() : null)
            .supplierMaterial(supplierMaterialConverter.toVo(schedule.getSupplierMaterial()))
            .itemLevel(schedule.getItemLevel())
            .supplierMaterialColor(schedule.getSupplierMaterialColor())
            .supplierMaterialSize(schedule.getSupplierMaterialSize())
            .totalAmount(schedule.getTotalAmount())
            .contractId(schedule.getContractId())
            .contractNo(schedule.getContractNo())
            .contracted(schedule.getContracted())
            .materialCategory(schedule.getMaterialCategory())
            .items(toItemDtos(schedule.getItems(), materialPlanConverterV2))
            .build();
    }

    private List<MaterialScheduleItemDto> toItemDtos(List<MaterialScheduleItem> items, MaterialPlanConverterV2 materialPlanConverterV2) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(item -> toItemDto(item, materialPlanConverterV2))
            .collect(Collectors.toList());
    }

    private MaterialScheduleItemDto toItemDto(MaterialScheduleItem item, MaterialPlanConverterV2 materialPlanConverterV2) {
        if (item == null) {
            return null;
        }
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);
        return MaterialScheduleItemDto.builder()
            .id(item.getId())
            .scheduleId(item.getSchedule() != null ? item.getSchedule().getId() : null)
            .planItemId(item.getPlanItem() != null ? item.getPlanItem().getId() : null)
            .planItem(materialPlanConverterV2.toPlanItemVo(item.getPlanItem()))
            .salesOrderItemId(item.getSalesOrderItemId())
            .salesOrderItem(salesOrderConverter.toItemVo(item.getSalesOrderItemId()).orElse(null))
            .supplierMaterialId(item.getSupplierMaterial() != null ? item.getSupplierMaterial().getId() : null)
            .supplierMaterial(supplierMaterialConverter.toVo(item.getSupplierMaterial()))
            .quantity(item.getQuantity())
            .unitPrice(item.getUnitPrice())
            .supplierMaterialColor(item.getSupplierMaterialColor())
            .supplierMaterialSize(item.getSupplierMaterialSize())
            .materialCategory(item.getMaterialCategory())
            .build();
    }

}
