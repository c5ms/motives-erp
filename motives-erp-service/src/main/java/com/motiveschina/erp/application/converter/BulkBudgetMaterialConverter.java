package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.BulkBudgetMaterialDto;
import com.motiveschina.erp.domain.order.BulkBudgetMaterial;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkBudgetMaterialConverter {

    public BulkBudgetMaterialDto toDto(BulkBudgetMaterial material) {
        if (material == null) {
            return null;
        }

        var materialConverter = SpringUtil.getBean(MaterialConverter.class);

        return BulkBudgetMaterialDto.builder()
            .id(material.getId())
            .version(material.getVersion())
            .category(material.getCategory())
            .type(material.getType())
            .styleNo(material.getStyleNo())
            .part(material.getPart())
            .materialId(material.getMaterial() != null ? material.getMaterial().getId() : null)
            .material(material.getMaterial() != null ? materialConverter.toVo(material.getMaterial().getId()).orElse(null) : null)
            .specification(material.getSpecification())
            .composition(material.getComposition())
            .width(material.getWidth())
            .weight(material.getWeight())
            .unit(material.getUnit())
            .remark(material.getRemark())
            .amount(material.getAmount())
            .build();
    }
}

