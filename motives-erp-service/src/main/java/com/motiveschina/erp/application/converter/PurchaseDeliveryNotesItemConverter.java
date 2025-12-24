package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseDeliveryNotesItemDto;
import com.motiveschina.erp.domain.purchasev2.PurchaseDeliveryNotesItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseDeliveryNotesItemConverter {

    public PurchaseDeliveryNotesItemDto toDto(PurchaseDeliveryNotesItem item) {
        if (item == null) {
            return null;
        }

        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);

        return PurchaseDeliveryNotesItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .purchaseContractItemId(item.getPurchaseContractItem() != null ? item.getPurchaseContractItem().getId() : null)
            .supplierMaterialId(item.getSupplierMaterial() != null ? item.getSupplierMaterial().getId() : null)
            .supplierMaterial(item.getSupplierMaterial() != null ? supplierMaterialConverter.toVo(item.getSupplierMaterial()) : null)
            .supplierProductNo(item.getSupplierProductNo())
            .color(item.getColor())
            .specification(item.getSpecification())
            .composition(item.getComposition())
            .baseQty(item.getBaseQty())
            .qty(item.getQty())
            .conversionRate(item.getConversionRate())
            .remark(item.getRemark())
            .build();
    }

    public List<PurchaseDeliveryNotesItemDto> toDtoList(List<PurchaseDeliveryNotesItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream().map(this::toDto).collect(Collectors.toList());
    }
}

