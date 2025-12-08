package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialConverter {

    private final MaterialRepository materialRepository;

    public Optional<MaterialDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialRepository.findById(id).map(this::toDto);
    }

    public MaterialDto toDto(Material material) {
        if (material == null) {
            return null;
        }
        return MaterialDto.builder()
            .id(material.getId())
            .version(material.getVersion())
            .category(material.getCategory())
            .subcategory(material.getSubcategory())
            .name(material.getName())
            .unit(material.getUnit())
            .remark(material.getRemark())
            .status(material.getStatus())
            .build();
    }

    public Optional<MaterialVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialRepository.findById(id).map(this::toVo);
    }

    public MaterialVo toVo(Material material) {
        if (material == null) {
            return null;
        }
        return MaterialVo.builder()
            .id(material.getId())
            .name(material.getName())
            .category(material.getCategory())
            .subcategory(material.getSubcategory())
            .unit(material.getUnit())
            .build();
    }
}

