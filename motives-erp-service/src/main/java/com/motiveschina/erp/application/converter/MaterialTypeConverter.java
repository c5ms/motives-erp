package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialTypeDto;
import com.motiveschina.erp.domain.common.material.MaterialType;
import com.motiveschina.erp.domain.common.material.MaterialTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialTypeConverter {

    private final MaterialTypeRepository materialTypeRepository;

    public Optional<MaterialTypeDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return materialTypeRepository.findById(id).map(this::toDto);
    }

    public MaterialTypeDto toDto(MaterialType materialType) {
        if (materialType == null) {
            return null;
        }
        return MaterialTypeDto.builder()
            .id(materialType.getId())
            .parentId(materialType.getParentId())
            .category(materialType.getCategory())
            .name(materialType.getName())
            .nature(materialType.getNature())
            .description(materialType.getDescription())
            .code(materialType.getCode())
            .path(materialType.getPath())
            .build();
    }
}
