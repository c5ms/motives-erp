package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.SupplierMaterialDto;
import com.motiveschina.erp.application.model.dto.SupplierMaterialPriceDto;
import com.motiveschina.erp.application.model.vo.SupplierMaterialVo;
import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.common.material.SupplierMaterialPrice;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierMaterialConverter {

    private final SupplierMaterialRepository supplierMaterialRepository;

    public Optional<SupplierMaterialDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return supplierMaterialRepository.findById(id).map(this::toDto);
    }

    public SupplierMaterialDto toDto(SupplierMaterial supplierMaterial) {
        if (supplierMaterial == null) {
            return null;
        }
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        return SupplierMaterialDto.builder()
            .id(supplierMaterial.getId())
            .name(supplierMaterial.getName())
            .category(supplierMaterial.getCategory())
            .materialId(supplierMaterial.getMaterialId())
            .type(supplierMaterial.getType())
            .supplierId(supplierMaterial.getSupplierId())
            .supplierProductNo(supplierMaterial.getSupplierProductNo())
            .internalProductNo(supplierMaterial.getInternalProductNo())
            .unit(supplierMaterial.getUnit())
            .invoiceName(supplierMaterial.getInvoiceName())
            .customsName(supplierMaterial.getCustomsName())
            .specification(supplierMaterial.getSpecification())
            .composition(supplierMaterial.getComposition())
            .color(supplierMaterial.getColor())
            .width(supplierMaterial.getWidth())
            .gramWeight(supplierMaterial.getGramWeight())
            .yarnCount(supplierMaterial.getYarnCount())
            .density(supplierMaterial.getDensity())
            .conversionRate(supplierMaterial.getConversionRate())
            .status(supplierMaterial.getStatus())
            .supplier(supplierConverter.toVo(supplierMaterial.getSupplierId()).orElse(null))
            .material(materialConverter.toVo(supplierMaterial.getMaterialId()).orElse(null))
            .prices(supplierMaterial.getPrices() != null ? supplierMaterial.getPrices().stream().map(this::toPriceDto).collect(Collectors.toList()) : null)
            .build();
    }

    public SupplierMaterialPriceDto toPriceDto(SupplierMaterialPrice price) {
        if (price == null) {
            return null;
        }
        return SupplierMaterialPriceDto.builder()
            .id(price.getId())
            .supplierMaterialId(price.getSupplierMaterial() != null ? price.getSupplierMaterial().getId() : null)
            .price(price.getPrice())
            .currency(price.getCurrency())
            .enabled(price.getEnabled())
            .enabledDate(price.getEnabledDate())
            .registerDate(price.getRegisterDate())
            .build();
    }

    public Optional<SupplierMaterialVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return supplierMaterialRepository.findById(id).map(this::toVo);
    }

    public SupplierMaterialVo toVo(SupplierMaterial supplierMaterial) {
        if (supplierMaterial == null) {
            return null;
        }
        return SupplierMaterialVo.builder()
            .id(supplierMaterial.getId())
            .name(supplierMaterial.getName())
            .category(supplierMaterial.getCategory())
            .materialId(supplierMaterial.getMaterialId())
            .type(supplierMaterial.getType())
            .supplierId(supplierMaterial.getSupplierId())
            .supplierProductNo(supplierMaterial.getSupplierProductNo())
            .internalProductNo(supplierMaterial.getInternalProductNo())
            .unit(supplierMaterial.getUnit())
            .invoiceName(supplierMaterial.getInvoiceName())
            .customsName(supplierMaterial.getCustomsName())
            .specification(supplierMaterial.getSpecification())
            .composition(supplierMaterial.getComposition())
            .color(supplierMaterial.getColor())
            .width(supplierMaterial.getWidth())
            .gramWeight(supplierMaterial.getGramWeight())
            .yarnCount(supplierMaterial.getYarnCount())
            .density(supplierMaterial.getDensity())
            .conversionRate(supplierMaterial.getConversionRate())
            .status(supplierMaterial.getStatus())
            .build();
    }
}
