package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractSummaryDto;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseContractSummaryConverter {

    public MaterialPurchaseContractSummaryDto toDto(MaterialPurchaseContractSummary summary) {
        if (summary == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var materialVo = summary.getMaterial() != null ? materialConverter.toVo(summary.getMaterial()) : null;
        return MaterialPurchaseContractSummaryDto.builder()
            .id(summary.getId())
            .version(summary.getVersion())
            .materialId(summary.getMaterial() != null ? summary.getMaterial().getId() : null)
            .material(materialVo)
            .quantity(summary.getQuantity())
            .totalAmountWithTax(summary.getAmount() != null ? summary.getAmount().getTotalAmountWithTax() : null)
            .totalAmount(summary.getAmount() != null ? summary.getAmount().getTotalAmount() : null)
            .taxAmount(summary.getAmount() != null ? summary.getAmount().getTaxAmount() : null)
            .build();
    }

}
