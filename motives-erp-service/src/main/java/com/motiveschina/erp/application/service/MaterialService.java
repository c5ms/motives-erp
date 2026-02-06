package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.query.MaterialQuery;
import com.motiveschina.erp.domain.common.material.*;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final MaterialTypeRepository materialTypeRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;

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
        material.setCustomer(Optional.ofNullable(dto.getCustomerId()).map(customerRepository::require).orElse(null));
        material.setSupplierArticle(dto.getSupplierArticle());
        material.setInternalArticle(dto.getInternalArticle());
        material.setCustomerArticle(dto.getCustomerArticle());
        material.setSource(dto.getSource());
        material.setPurchaseUnit(dto.getPurchaseUnit());
        material.setPurchaseCurrency(dto.getPurchaseCurrency());
        material.setBaseUnit(dto.getBaseUnit());
        material.setInvoiceName(dto.getInvoiceName());
        material.setTechnique(dto.getTechnique());
        material.setConstruction(dto.getConstruction());
        material.setDensity(dto.getDensity());
        material.setComposition(dto.getComposition());
        material.setCompositionEn(dto.getCompositionEn());
        material.setInvoiceNameEn(dto.getInvoiceNameEn());
        material.setSpecification(dto.getSpecification());
        material.setWeight(dto.getWeight());
        material.setConversionRate(dto.getConversionRate());
        material.setMinimumOrderQuantity(dto.getMinimumOrderQuantity());
        material.setProductionCycleDays(dto.getProductionCycleDays());
        material.setRemark(dto.getRemark());
        material.setColor(dto.getColor());
        material.setColorEn(dto.getColorEn());
        material.setPrice(dto.getPrice());
        material.setSpecialPrice(dto.getSpecialPrice());
        material.setExclusivePrice(dto.getExclusivePrice());

        material.setStatus(dto.getStatus());

        if (material.isNew()) {
            material.setStatus(MaterialStatus.DRAFT);
        }

        materialRepository.save(material);
        return material;
    }

    @Transactional(rollbackFor = Exception.class)
    public Material submit(Long id) {
        var material = materialRepository.require(id);
        material.enable();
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
        materialRepository.delete(material);
    }

    @Transactional(readOnly = true)
    public Page<Material> query(MaterialQuery query, Pageable pageable) {
        var filter = MaterialFilter.builder()
            .type(query.getType())
            .supplierId(query.getSupplierId())
            .customerId(query.getCustomerId())
            .supplierArticle(query.getSupplierArticle())
            .customerArticle(query.getCustomerArticle())
            .internalArticle(query.getInternalArticle())
            .keyword(query.getKeyword())
            .status(query.getStatus())
            .build();
        return materialRepository.query(filter, pageable);
    }

    /** 相似物料列表（不分页）：按供应商、供应商品号、客户品号、我司品号查询，用于登记单防重复 */
    @Transactional(readOnly = true)
    public java.util.List<Material> listSimilar(Long supplierId, String supplierArticle, String customerArticle, String internalArticle) {
        var filter = MaterialFilter.builder()
            .supplierId(supplierId)
            .supplierArticle(supplierArticle != null && !supplierArticle.isBlank() ? supplierArticle.trim() : null)
            .customerArticle(customerArticle != null && !customerArticle.isBlank() ? customerArticle.trim() : null)
            .internalArticle(internalArticle != null && !internalArticle.isBlank() ? internalArticle.trim() : null)
            .build();
        var page = materialRepository.query(filter, PageRequest.of(0, Integer.MAX_VALUE));
        return page.getContent();
    }

}

