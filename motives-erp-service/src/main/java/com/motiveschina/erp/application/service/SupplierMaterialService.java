package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.SupplierMaterialDto;
import com.motiveschina.erp.application.model.query.SupplierMaterialQuery;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.common.material.SupplierMaterialFilter;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.common.material.SupplierMaterialStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SupplierMaterialService {

    private final SupplierMaterialRepository supplierMaterialRepository;
    private final MaterialRepository materialRepository;

    @Transactional(rollbackFor = Exception.class)
    public SupplierMaterial save(SupplierMaterialDto dto) {
        var supplierMaterial = Optional.ofNullable(dto.getId())
            .map(supplierMaterialRepository::require)
            .orElseGet(SupplierMaterial::new);

        AssertionUtils.must(supplierMaterialRepository.findBySupplierIdAndSupplierProductNo(dto.getSupplierId(), dto.getSupplierProductNo(), dto.getId()).isEmpty(), SupplierMaterial.DUPLICATED_SUPPLIER_PRODUCT_NO);

        if (supplierMaterial.isNew()) {
            var material = materialRepository.require(dto.getMaterialId());
            AssertionUtils.must(material.getCategory() == dto.getCategory(), SupplierMaterial.MATERIAL_CANNOT_BE_CHANGED);
            supplierMaterial.setCategory(dto.getCategory());
            supplierMaterial.setMaterialId(material.getId());
            supplierMaterial.setSubcategory(material.getSubcategory());
            supplierMaterial.setStatus(SupplierMaterialStatus.DRAFT);
        } else {
            AssertionUtils.must(supplierMaterial.getMaterialId() == null || supplierMaterial.getMaterialId().equals(dto.getMaterialId()), SupplierMaterial.MATERIAL_CANNOT_BE_CHANGED);
        }

        supplierMaterial.setName(dto.getName());
        supplierMaterial.setSupplierId(dto.getSupplierId());
        supplierMaterial.setSupplierProductNo(dto.getSupplierProductNo());
        supplierMaterial.setInternalProductNo(dto.getInternalProductNo());
        supplierMaterial.setCurrency(dto.getCurrency());
        supplierMaterial.setUnit(dto.getUnit());
        supplierMaterial.setInvoiceName(dto.getInvoiceName());
        supplierMaterial.setCustomsName(dto.getCustomsName());
        supplierMaterial.setSpecification(dto.getSpecification());
        supplierMaterial.setComposition(dto.getComposition());
        supplierMaterial.setWidth(dto.getWidth());
        supplierMaterial.setGramWeight(dto.getGramWeight());
        supplierMaterial.setConversionRate(dto.getConversionRate());

        supplierMaterialRepository.save(supplierMaterial);
        return supplierMaterial;
    }

    @Transactional(rollbackFor = Exception.class)
    public SupplierMaterial submit(Long id) {
        var supplierMaterial = supplierMaterialRepository.require(id);
        supplierMaterial.submit();
        supplierMaterialRepository.save(supplierMaterial);
        return supplierMaterial;
    }

    @Transactional(rollbackFor = Exception.class)
    public SupplierMaterial enable(Long id) {
        var supplierMaterial = supplierMaterialRepository.require(id);
        supplierMaterial.enable();
        supplierMaterialRepository.save(supplierMaterial);
        return supplierMaterial;
    }

    @Transactional(rollbackFor = Exception.class)
    public SupplierMaterial disable(Long id) {
        var supplierMaterial = supplierMaterialRepository.require(id);
        supplierMaterial.disable();
        supplierMaterialRepository.save(supplierMaterial);
        return supplierMaterial;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var supplierMaterial = supplierMaterialRepository.require(id);
        AssertionUtils.must(supplierMaterial.getStatus() == SupplierMaterialStatus.DRAFT, SupplierMaterial.INVALID_STATUS);
        supplierMaterialRepository.delete(supplierMaterial);
    }

    @Transactional(readOnly = true)
    public Page<SupplierMaterial> query(SupplierMaterialQuery query, Pageable pageable) {
        var filter = SupplierMaterialFilter.builder()
            .name(query.getName())
            .category(query.getCategory())
            .subcategory(query.getSubcategory())
            .supplierId(query.getSupplierId())
            .supplierProductNo(query.getSupplierProductNo())
            .status(query.getStatus())
            .build();
        return supplierMaterialRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<SupplierMaterial> list(SupplierMaterialQuery query, Sort sort) {
        var filter = SupplierMaterialFilter.builder()
            .name(query.getName())
            .category(query.getCategory())
            .supplierId(query.getSupplierId())
            .supplierProductNo(query.getSupplierProductNo())
            .status(query.getStatus())
            .build();
        return supplierMaterialRepository.query(filter, sort);
    }
}
