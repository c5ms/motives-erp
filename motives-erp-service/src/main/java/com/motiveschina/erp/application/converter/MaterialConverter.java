package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialConverter {

    private final MaterialRepository materialRepository;

    public Optional<MaterialDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return materialRepository.findById(id).map(this::toDto);
    }

    public MaterialDto toDto(Material material) {
        if (material == null) {
            return null;
        }
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        return MaterialDto.builder()
            .id(material.getId())
            .code(material.getCode())
            .category(material.getCategory())
            .type(material.getType())
            .path(material.getPath())
            .nature(material.getNature())
            .supplierMaterialNo(material.getSupplierMaterialNo())
            .internalMaterialNo(material.getInternalMaterialNo())
            .source(material.getSource())
            .purchaseUnit(material.getPurchaseUnit())
            .purchaseCurrency(material.getPurchaseCurrency())
            .purchasePrice(material.getPurchasePrice())
            .baseUnit(material.getBaseUnit())
            .invoiceName(material.getInvoiceName())
            .customsName(material.getCustomsName())
            .specification(material.getSpecification())
            .composition(material.getComposition())
            .width(material.getWidth())
            .weight(material.getWeight())
            .conversionRate(material.getConversionRate())
            .remark(material.getRemark())
            .color(material.getColor())
            .specialPrice(material.getSpecialPrice())
            .status(material.getStatus())
            .supplier(supplierConverter.toVo(material.getSupplier()))
            .supplierId(material.getSupplier() != null ? material.getSupplier().getId() : null)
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
            .code(material.getCode())
            .category(material.getCategory())
            .type(material.getType())
            .path(material.getPath())
            .source(material.getSource())
            .supplierId(material.getSupplier() != null ? material.getSupplier().getId() : null)
            .supplierMaterialNo(material.getSupplierMaterialNo())
            .internalMaterialNo(material.getInternalMaterialNo())
            .purchaseUnit(material.getPurchaseUnit())
            .purchaseCurrency(material.getPurchaseCurrency())
            .purchasePrice(material.getPurchasePrice())
            .baseUnit(material.getBaseUnit())
            .invoiceName(material.getInvoiceName())
            .customsName(material.getCustomsName())
            .specification(material.getSpecification())
            .composition(material.getComposition())
            .width(material.getWidth())
            .weight(material.getWeight())
            .conversionRate(material.getConversionRate())
            .remark(material.getRemark())
            .color(material.getColor())
            .specialPrice(material.getSpecialPrice())
            .status(material.getStatus())
            .build();
    }
}
