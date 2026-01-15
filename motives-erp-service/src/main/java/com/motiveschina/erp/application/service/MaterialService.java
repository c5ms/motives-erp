package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.query.MaterialQuery;
import com.motiveschina.erp.domain.common.material.*;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final MaterialTypeRepository materialTypeRepository;
    private final SupplierRepository supplierRepository;

    @Transactional(rollbackFor = Exception.class)
    public Material save(MaterialDto dto) {
        var material = Optional.ofNullable(dto.getId())
            .map(materialRepository::require)
            .orElseGet(Material::new);

        var supplier = supplierRepository.require(dto.getSupplierId());
        var materialType = materialTypeRepository.findByCode(dto.getType());

        material.setCode(dto.getCode());
        material.setType(materialType.getCode());
        material.setPath(materialType.getPath());
        material.setCategory(materialType.getCategory());
        material.setNature(materialType.getNature());
        material.setSupplier(supplier);
        material.setSupplierMaterialNo(dto.getSupplierMaterialNo());
        material.setInternalMaterialNo(dto.getInternalMaterialNo());
        material.setSource(dto.getSource());
        material.setPurchaseUnit(dto.getPurchaseUnit());
        material.setPurchaseCurrency(dto.getPurchaseCurrency());
        material.setBaseUnit(dto.getBaseUnit());
        material.setInvoiceName(dto.getInvoiceName());
        material.setCustomsName(dto.getCustomsName());
        material.setSpecification(dto.getSpecification());
        material.setComposition(dto.getComposition());
        material.setWidth(dto.getWidth());
        material.setWeight(dto.getWeight());
        material.setConversionRate(dto.getConversionRate());
        material.setRemark(dto.getRemark());
        material.setColor(dto.getColor());
        material.setSpecialPrice(BooleanUtils.isTrue(dto.getSpecialPrice()));
        material.setPurchasePrice(dto.getPurchasePrice());
        material.setStatus(dto.getStatus());

        material.tidy();
        materialRepository.save(material);
        return material;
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

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var material = materialRepository.require(id);
        AssertionUtils.must(material.getStatus() == MaterialStatus.DRAFT, "物料已提交，不可删除");
        materialRepository.delete(material);
    }

    @Transactional(readOnly = true)
    public Page<Material> query(MaterialQuery query, Pageable pageable) {
        var filter = MaterialFilter.builder()
            .type(query.getType())
            .supplierId(query.getSupplierId())
            .customerId(query.getCustomerId())
            .supplierProductNo(query.getSupplierProductNo())
            .internalMaterialNo(query.getInternalMaterialNo())
            .customerMaterialNo(query.getCustomerMaterialNo())
            .status(query.getStatus())
            .build();
        return materialRepository.query(filter, pageable);
    }

}

