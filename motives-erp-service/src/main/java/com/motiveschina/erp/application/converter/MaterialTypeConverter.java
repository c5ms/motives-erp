package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialTypeDto;
import com.motiveschina.erp.domain.sys.material.MaterialType;
import com.motiveschina.erp.domain.sys.material.MaterialTypeRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialTypeConverter {

    private final MaterialTypeRepository materialTypeRepository;
    private final ModelMapper modelMapper;

    public MaterialTypeDto toDto(MaterialType materialType) {
        if (materialType == null) return null;
        return modelMapper.map(materialType, MaterialTypeDto.class);
    }
}
