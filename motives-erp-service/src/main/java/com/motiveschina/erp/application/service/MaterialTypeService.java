package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialTypeDto;
import com.motiveschina.erp.domain.common.material.MaterialType;
import com.motiveschina.erp.domain.common.material.MaterialTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialTypeService {

    private final MaterialTypeRepository materialTypeRepository;

    @Transactional(rollbackFor = Exception.class)
    public MaterialType save(MaterialTypeDto dto) {
        var materialType = Optional.ofNullable(dto.getId())
            .map(materialTypeRepository::require)
            .orElseGet(MaterialType::new);

        materialType.setCategory(dto.getCategory());
        materialType.setName(dto.getName());
        materialType.setNature(dto.getNature());
        materialType.setDescription(dto.getDescription());
        materialType.setParentId(dto.getParentId());

        materialTypeRepository.save(materialType);

        if (materialType.getParentId() != null) {
            var parent = materialTypeRepository.require(materialType.getParentId());
            materialType.setCode(parent.getCode() + "-" + materialType.getId());
            materialType.setPath(parent.getPath() + "/" + materialType.getName());
        } else {
            materialType.setCode(dto.getCategory().getCode() + "-" + materialType.getId());
            materialType.setPath(dto.getCategory().getLabel() + "/" + materialType.getName());
        }

        materialTypeRepository.save(materialType);
        return materialType;
    }


    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var materialType = materialTypeRepository.require(id);
        materialTypeRepository.delete(materialType);
    }

    @Transactional(readOnly = true)
    public List<MaterialType> listAll() {
        return materialTypeRepository.findAll();
    }
}
