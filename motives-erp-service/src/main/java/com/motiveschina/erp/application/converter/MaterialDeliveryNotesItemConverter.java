package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialDeliveryNotesItemDto;
import com.motiveschina.erp.domain.purchase.MaterialDeliveryNotesItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialDeliveryNotesItemConverter {

    public MaterialDeliveryNotesItemDto toDto(MaterialDeliveryNotesItem item) {
        if (item == null) {
            return null;
        }

        var materialPurchaseItemConverter = SpringUtil.getBean(MaterialPurchaseItemConverter.class);
        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);

        return MaterialDeliveryNotesItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .materialPurchaseItemId(item.getMaterialPurchaseItem() != null ? item.getMaterialPurchaseItem().getId() : null)
            .materialPurchaseItem(item.getMaterialPurchaseItem() != null ? materialPurchaseItemConverter.toVo(item.getMaterialPurchaseItem().getId()).orElse(null) : null)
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

    public List<MaterialDeliveryNotesItemDto> toDtoList(List<MaterialDeliveryNotesItem> items) {
        if (items == null) {
            return null;
        }
        return items.stream().map(this::toDto).collect(Collectors.toList());
    }
}

