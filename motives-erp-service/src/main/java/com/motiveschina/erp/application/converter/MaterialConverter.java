package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.dto.MaterialPriceDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialPrice;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.stream.Collectors;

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
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        return MaterialDto.builder()
            .id(material.getId())
            .name(material.getName())
            .category(material.getCategory())
            .type(material.getType())
            .supplierMaterialNo(material.getSupplierMaterialNo())
            .internalMaterialNo(material.getInternalMaterialNo())
            .customerMaterialNo(material.getCustomerMaterialNo())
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
            .customer(customerConverter.toVo(material.getCustomer()))
            .customerId(material.getCustomer() != null ? material.getCustomer().getId() : null)
            .prices(material.getPrices() != null ? material.getPrices().stream().map(this::toPriceDto).collect(Collectors.toList()) : null)
            .build();
    }

    public MaterialPriceDto toPriceDto(MaterialPrice price) {
        if (price == null) {
            return null;
        }
        return MaterialPriceDto.builder()
            .id(price.getId())
            .materialId(price.getMaterial() != null ? price.getMaterial().getId() : null)
            .price(price.getPrice())
            .enabled(price.getEnabled())
            .enabledDate(price.getEnabledDate())
            .registerDate(price.getRegisterDate())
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
            .name(material.getName())
            .category(material.getCategory())
            .type(material.getType())
            .source(material.getSource())
            .supplierId(material.getSupplier() != null ? material.getSupplier().getId() : null)
            .supplierMaterialNo(material.getSupplierMaterialNo())
            .internalMaterialNo(material.getInternalMaterialNo())
            .customerMaterialNo(material.getCustomerMaterialNo())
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
            .customerId(material.getCustomer() != null ? material.getCustomer().getId() : null)
            .build();
    }
}
