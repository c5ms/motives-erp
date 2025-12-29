package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.SupplierMaterialDto;
import com.motiveschina.erp.application.model.dto.SupplierMaterialPriceDto;
import com.motiveschina.erp.application.model.query.SupplierMaterialQuery;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.common.material.SupplierMaterialFilter;
import com.motiveschina.erp.domain.common.material.SupplierMaterialPrice;
import com.motiveschina.erp.domain.common.material.SupplierMaterialPriceRepository;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.common.material.SupplierMaterialStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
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
public class SupplierMaterialService {

    private final SupplierMaterialRepository supplierMaterialRepository;
    private final MaterialRepository materialRepository;
    private final SupplierMaterialPriceRepository supplierMaterialPriceRepository;

    @Transactional(rollbackFor = Exception.class)
    public SupplierMaterial save(SupplierMaterialDto dto) {
        var supplierMaterial = Optional.ofNullable(dto.getId())
            .map(supplierMaterialRepository::require)
            .orElseGet(SupplierMaterial::new);

        if (supplierMaterial.isNew()) {
            var material = materialRepository.require(dto.getMaterialId());
            supplierMaterial.setCategory(dto.getCategory());
            supplierMaterial.setMaterialId(material.getId());
            supplierMaterial.setType(material.getType());
            supplierMaterial.setStatus(SupplierMaterialStatus.DRAFT);
        }
        supplierMaterial.setName(dto.getName());
        supplierMaterial.setSupplierId(dto.getSupplierId());
        supplierMaterial.setSupplierProductNo(dto.getSupplierProductNo());
        supplierMaterial.setInternalProductNo(dto.getInternalProductNo());
        supplierMaterial.setUnit(dto.getUnit());
        supplierMaterial.setInvoiceName(dto.getInvoiceName());
        supplierMaterial.setCustomsName(dto.getCustomsName());
        supplierMaterial.setSpecification(dto.getSpecification());
        supplierMaterial.setComposition(dto.getComposition());
        supplierMaterial.setColor(dto.getColor());
        supplierMaterial.setWidth(dto.getWidth());
        supplierMaterial.setGramWeight(dto.getGramWeight());
        supplierMaterial.setYarnCount(dto.getYarnCount());
        supplierMaterial.setDensity(dto.getDensity());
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
            .type(query.getType())
            .supplierId(query.getSupplierId())
            .materialId(query.getMaterialId())
            .materialName(query.getMaterialName())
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
            .materialId(query.getMaterialId())
            .supplierProductNo(query.getSupplierProductNo())
            .status(query.getStatus())
            .build();
        return supplierMaterialRepository.query(filter, sort);
    }

    @Transactional(rollbackFor = Exception.class)
    public SupplierMaterialPrice createPrice(SupplierMaterialPriceDto dto) {
        var supplierMaterial = supplierMaterialRepository.require(dto.getSupplierMaterialId());
        var price = new SupplierMaterialPrice();
        price.setSupplierMaterial(supplierMaterial);
        price.setPrice(dto.getPrice());
        price.setCurrency(dto.getCurrency());
        price.setEnabled(true);
        price.setEnabledDate(LocalDate.now());
        price.setRegisterDate(LocalDate.now());
        supplierMaterial.getPrices().add(price);
        supplierMaterialRepository.save(supplierMaterial);
        return price;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deletePrice(Long priceId) {
        var price = supplierMaterialPriceRepository.require(priceId);
        supplierMaterialPriceRepository.delete(price);
    }

    @Transactional(rollbackFor = Exception.class)
    public SupplierMaterialPrice enablePrice(Long priceId) {
        var price = supplierMaterialPriceRepository.require(priceId);
        price.enable();
        supplierMaterialPriceRepository.save(price);
        return price;
    }

    @Transactional(rollbackFor = Exception.class)
    public SupplierMaterialPrice disablePrice(Long priceId) {
        var price = supplierMaterialPriceRepository.require(priceId);
        price.disable();
        supplierMaterialPriceRepository.save(price);
        return price;
    }
}
