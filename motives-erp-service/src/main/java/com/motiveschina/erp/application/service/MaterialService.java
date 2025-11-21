package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialConverter;
import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.query.MaterialQuery;
import com.motiveschina.erp.application.model.vo.MaterialCategory;
import com.motiveschina.erp.application.model.vo.MaterialSubcategory;
import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.clause.ClauseStatus;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialFilter;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.material.MaterialStatus;
import com.motiveschina.erp.domain.dictionary.BizDictStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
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

    @Transactional(rollbackFor = Exception.class)
    public Material save(MaterialDto dto) {
        var material = Optional.ofNullable(dto.getId())
            .map(materialRepository::require)
            .orElseGet(Material::new);

        if (material.isNew()) {
            material.setStatus(MaterialStatus.DRAFT);
        }

        material.setCategory(dto.getCategory());
        material.setSubcategory(dto.getSubcategory());
        material.setName(dto.getName());
        material.setUnit(dto.getUnit());
        material.setRemark(dto.getRemark());

        return materialRepository.save(material);
    }


    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var material = materialRepository.require(id);
        AssertionUtils.must(material.getStatus() == MaterialStatus.DRAFT, Material.INVALID_STATUS);
        materialRepository.delete(material);
    }

    @Transactional(rollbackFor = Exception.class)
    public Material submit(Long id) {
        var material = materialRepository.require(id);
        material.submit();
        materialRepository.save(material);
        return material;
    }

    @Transactional(rollbackFor = Exception.class)
    public Material enable(Long id) {
        var material = materialRepository.require(id);
        material.enable();
        materialRepository.save(material);
        return material;
    }

    @Transactional(rollbackFor = Exception.class)
    public Material disable(Long id) {
        var material = materialRepository.require(id);
        material.disable();
        materialRepository.save(material);
        return material;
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

}

