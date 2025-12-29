package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialScheduleDto;
import com.motiveschina.erp.application.model.dto.MaterialScheduleItemDto;
import com.motiveschina.erp.domain.plan.material.MaterialSchedule;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleItem;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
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
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var materialPlanConverter = SpringUtil.getBean(MaterialPlanConverter.class);
        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);
        return MaterialScheduleDto.builder()
            .id(schedule.getId())
            .planId(schedule.getPlan() != null ? schedule.getPlan().getId() : null)
            .bulkOrderId(schedule.getBulkOrderId())
            .supplierId(schedule.getSupplier() != null ? schedule.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(schedule.getSupplier() != null ? schedule.getSupplier().getId() : null).orElse(null))
            .bulkOrder(bulkOrderConverter.toVo(schedule.getBulkOrderId()).orElse(null))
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
            .contractStatus(schedule.getContractStatus())
            .materialCategory(schedule.getMaterialCategory())
            .items(toItemDtos(schedule.getItems(), materialPlanConverter))
            .build();
    }

    private List<MaterialScheduleItemDto> toItemDtos(List<MaterialScheduleItem> items, MaterialPlanConverter materialPlanConverter) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(item -> toItemDto(item, materialPlanConverter))
            .collect(Collectors.toList());
    }

    private MaterialScheduleItemDto toItemDto(MaterialScheduleItem item, MaterialPlanConverter materialPlanConverter) {
        if (item == null) {
            return null;
        }
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);
        return MaterialScheduleItemDto.builder()
            .id(item.getId())
            .scheduleId(item.getSchedule() != null ? item.getSchedule().getId() : null)
            .planItemId(item.getPlanItem() != null ? item.getPlanItem().getId() : null)
            .planItem(materialPlanConverter.toPlanItemVo(item.getPlanItem()))
            .bulkOrderItemId(item.getBulkOrderItemId())
            .bulkOrderItem(bulkOrderConverter.toItemVo(item.getBulkOrderItemId()).orElse(null))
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
