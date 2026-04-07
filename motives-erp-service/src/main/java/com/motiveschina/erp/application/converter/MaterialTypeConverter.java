package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialTypeDto;
import com.motiveschina.erp.domain.sys.material.MaterialType;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MaterialTypeConverter {

    private final ModelMapper modelMapper;

    public MaterialTypeDto toDto(MaterialType materialType) {
        if (materialType == null) return null;
        return modelMapper.map(materialType, MaterialTypeDto.class);
    }
}
