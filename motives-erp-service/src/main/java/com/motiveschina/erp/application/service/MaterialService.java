package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.dto.MaterialPriceDto;
import com.motiveschina.erp.application.model.query.MaterialQuery;
import com.motiveschina.erp.domain.common.material.*;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import org.apache.commons.lang3.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private static final ErrorCode CUSTOMER_MATERIAL_NO_REQUIRED = SimpleErrorCode.of("CUSTOMER_MATERIAL_NO_REQUIRED", "客户指定物料必须填写客户品号");
    private static final ErrorCode CUSTOMER_REQUIRED = SimpleErrorCode.of("CUSTOMER_REQUIRED", "客户指定物料必须选择客户");

    private final MaterialRepository materialRepository;
    private final MaterialPriceRepository materialPriceRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;

    @Transactional(rollbackFor = Exception.class)
    public Material save(MaterialDto dto) {
        var material = Optional.ofNullable(dto.getId())
            .map(materialRepository::require)
            .orElseGet(Material::new);

        if (material.isNew()) {
            material.setCategory(dto.getCategory());
            material.setStatus(MaterialStatus.DRAFT);
        }

        var supplier = supplierRepository.require(dto.getSupplierId());

        material.setName(dto.getName());
        material.setType(dto.getType());
        material.setSupplier(supplier);
        material.setSupplierMaterialNo(dto.getSupplierMaterialNo());
        material.setInternalMaterialNo(dto.getInternalMaterialNo());
        material.setCustomerMaterialNo(dto.getCustomerMaterialNo());
        material.setSource(dto.getSource());
        if (material.getSource() == MaterialSource.CUSTOMER) {
            AssertionUtils.must(dto.getCustomerId() != null, CUSTOMER_REQUIRED);
            AssertionUtils.must(StringUtils.isNotBlank(material.getCustomerMaterialNo()), CUSTOMER_MATERIAL_NO_REQUIRED);
            var customer = customerRepository.require(dto.getCustomerId());
            material.setCustomer(customer);
        } else {
            material.setCustomer(null);
        }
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
        material.setSpecialPrice(dto.getSpecialPrice() != null ? dto.getSpecialPrice() : false);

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
            .name(query.getName())
            .category(query.getCategory())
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

    @Transactional(readOnly = true)
    public List<Material> list(MaterialQuery query, Sort sort) {
        var filter = MaterialFilter.builder()
            .name(query.getName())
            .category(query.getCategory())
            .supplierId(query.getSupplierId())
            .customerId(query.getCustomerId())
            .supplierProductNo(query.getSupplierProductNo())
            .internalMaterialNo(query.getInternalMaterialNo())
            .customerMaterialNo(query.getCustomerMaterialNo())
            .status(query.getStatus())
            .build();
        return materialRepository.query(filter, sort);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPrice createPrice(MaterialPriceDto dto) {
        var material = materialRepository.require(dto.getMaterialId());
        var price = new MaterialPrice();
        price.setMaterial(material);
        price.setPrice(dto.getPrice());
        price.setEnabled(false);
        price.setEnabledDate(LocalDate.now());
        price.setRegisterDate(LocalDate.now());
        material.getPrices().add(price);
        materialRepository.save(material);
        return price;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deletePrice(Long priceId) {
        var price = materialPriceRepository.require(priceId);
        materialPriceRepository.delete(price);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPrice enablePrice(Long priceId) {
        var price = materialPriceRepository.require(priceId);
        price.getMaterial().enablePrice(priceId);
        materialPriceRepository.save(price);
        return price;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPrice disablePrice(Long priceId) {
        var price = materialPriceRepository.require(priceId);
        price.disable();
        materialPriceRepository.save(price);
        return price;
    }
}

