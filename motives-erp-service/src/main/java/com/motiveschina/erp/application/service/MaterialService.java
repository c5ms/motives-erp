package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialConverter;
import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.query.MaterialQuery;
import com.motiveschina.erp.application.model.vo.MaterialCategory;
import com.motiveschina.erp.application.model.vo.MaterialSubcategory;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialFilter;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.dictionary.BizDictStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final MaterialConverter materialConverter;

    @Transactional(rollbackFor = Exception.class)
    public Material save(MaterialDto dto) {
        var material = Optional.ofNullable(dto.getId())
            .map(materialRepository::require)
            .orElseGet(Material::new);
        material.setCategory(dto.getCategory());
        material.setSubcategory(dto.getSubcategory());
        material.setName(dto.getName());
        material.setUnit(dto.getUnit());
        material.setRemark(dto.getRemark());
        material.setStatus(Optional.ofNullable(dto.getStatus()).orElse(BizDictStatus.ENABLED));
        return materialRepository.save(material);
    }

    @Transactional(rollbackFor = Exception.class)
    public Material toggleStatus(Long id) {
        var material = materialRepository.require(id);
        if (material.getStatus() == BizDictStatus.ENABLED) {
            material.setStatus(BizDictStatus.DISABLED);
        } else if (material.getStatus() == BizDictStatus.DISABLED) {
            material.setStatus(BizDictStatus.ENABLED);
        }
        return materialRepository.save(material);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var material = materialRepository.require(id);
        materialRepository.delete(material);
    }

    @Transactional(readOnly = true)
    public Page<Material> query(MaterialQuery query, Pageable pageable) {
        var filter = MaterialFilter.builder()
            .category(query.getCategory())
            .subcategory(query.getSubcategory())
            .name(query.getName())
            .status(query.getStatus())
            .build();
        return materialRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<Material> list(MaterialQuery query, Sort sort) {
        var filter = MaterialFilter.builder()
            .category(query.getCategory())
            .subcategory(query.getSubcategory())
            .name(query.getName())
            .status(query.getStatus())
            .build();
        return materialRepository.query(filter, sort);
    }

    @Transactional(readOnly = true)
    public List<MaterialCategory> buildCategoryTree(MaterialQuery query) {
        var filter = MaterialFilter.builder()
            .category(query.getCategory())
            .subcategory(query.getSubcategory())
            .name(query.getName())
            .status(query.getStatus())
            .build();
        List<Material> materials = materialRepository.query(filter, Sort.by("category", "subcategory", "name"));
        return buildTree(materials);
    }

    private List<MaterialCategory> buildTree(List<Material> materials) {
        Map<com.motiveschina.erp.domain.common.material.CategoryType, List<Material>> categoryMap = materials.stream()
            .collect(Collectors.groupingBy(Material::getCategory));
        return categoryMap.entrySet().stream()
            .map(entry -> {
                var category = entry.getKey();
                var categoryMaterials = entry.getValue();
                Map<String, List<Material>> subcategoryMap = categoryMaterials.stream()
                    .collect(Collectors.groupingBy(Material::getSubcategory));
                List<MaterialSubcategory> subcategories = subcategoryMap.entrySet().stream()
                    .map(subEntry -> {
                        var subcategory = subEntry.getKey();
                        var subcategoryMaterials = subEntry.getValue();
                        List<MaterialDto> materialDtos = subcategoryMaterials.stream()
                            .map(this::toDto)
                            .collect(Collectors.toList());
                        return MaterialSubcategory.builder()
                            .subcategory(subcategory)
                            .children(materialDtos)
                            .build();
                    })
                    .collect(Collectors.toList());
                return MaterialCategory.builder()
                    .category(category)
                    .categoryLabel(category.getLabel())
                    .children(subcategories)
                    .build();
            })
            .collect(Collectors.toList());
    }

    private MaterialDto toDto(Material material) {
        return materialConverter.toDto(material);
    }
}

