package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkBudgetMaterialDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetMaterial;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkBudgetMaterialConverter {

    private final MaterialRepository materialRepository;
    private final ModelMapper modelMapper;

    public BulkBudgetMaterialDto toDto(BulkBudgetMaterial material) {
        if (material == null) return null;
        var materialId = material.getMaterial() != null ? material.getMaterial().getId() : null;
        return modelMapper.map(material, BulkBudgetMaterialDto.class)
            .setMaterialId(materialId)
            .setMaterial(Optional.ofNullable(materialId).flatMap(materialRepository::findById).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null));
    }
}

