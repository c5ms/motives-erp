package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractSummaryDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractSummary;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseContractSummaryConverter {

    private final MaterialRepository materialRepository;
    private final ModelMapper modelMapper;

    public MaterialPurchaseContractSummaryDto toDto(MaterialPurchaseContractSummary summary) {
        if (summary == null) return null;
        var materialId = summary.getMaterial() != null ? summary.getMaterial().getId() : null;
        var amount = summary.getAmount();
        return modelMapper.map(summary, MaterialPurchaseContractSummaryDto.class)
            .setMaterialId(materialId)
            .setMaterial(Optional.ofNullable(materialId).flatMap(materialRepository::findById).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setTotalAmountWithTax(amount != null ? amount.getTotalAmountWithTax() : null)
            .setTotalAmount(amount != null ? amount.getTotalAmount() : null)
            .setTaxAmount(amount != null ? amount.getTaxAmount() : null);
    }
}
