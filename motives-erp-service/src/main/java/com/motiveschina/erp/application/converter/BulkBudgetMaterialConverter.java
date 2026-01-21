package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.BulkBudgetMaterialDto;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetMaterial;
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
            .part(material.getPart())
            .materialId(material.getMaterial() != null ? material.getMaterial().getId() : null)
            .material(material.getMaterial() != null ? materialConverter.toVo(material.getMaterial().getId()).orElse(null) : null)
            .name(material.getName())
            .remark(material.getRemark())
            .consumption(material.getConsumption())
            .materialCode(material.getMaterialCode())
            .materialName(material.getMaterialName())
            .materialColor(material.getMaterialColor())
            .materialSpecification(material.getMaterialSpecification())
            .useUnit(material.getUseUnit())
            .conversionRate(material.getConversionRate())
            .purchasePrice(material.getPurchasePrice())
            .purchaseCurrency(material.getPurchaseCurrency())
            .amountExcludingTax(material.getAmountExcludingTax())
            .amountIncludingTax(material.getAmountIncludingTax())
            .usdAmountExcludingTax(material.getUsdAmountExcludingTax())
            .usdAmountIncludingTax(material.getUsdAmountIncludingTax())
            .taxRate(material.getTaxRate())
            .build();
    }
}

