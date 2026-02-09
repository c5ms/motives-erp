package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.partner.Customer;
import lombok.RequiredArgsConstructor;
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
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        return MaterialDto.builder()
            .id(material.getId())
            .code(material.getCode())
            .category(material.getCategory())
            .type(material.getType())
            .path(material.getPath())
            .nature(material.getNature())
            .supplierArticle(material.getSupplierArticle())
            .internalArticle(material.getInternalArticle())
            .customerArticle(material.getCustomerArticle())
            .source(material.getSource())
            .purchaseUnit(material.getPurchaseUnit())
            .purchaseCurrency(material.getPurchaseCurrency())
            .baseUnit(material.getBaseUnit())
            .invoiceName(material.getInvoiceName())
            .invoiceNameEn(material.getInvoiceNameEn())
            .technique(material.getTechnique())
            .construction(material.getConstruction())
            .density(material.getDensity())
            .composition(material.getComposition())
            .compositionEn(material.getCompositionEn())
            .specification(material.getSpecification())
            .weight(material.getWeight())
            .conversionRate(material.getConversionRate())
            .minimumOrderQuantity(material.getMinimumOrderQuantity())
            .productionCycleDays(material.getProductionCycleDays())
            .remark(material.getRemark())
            .color(material.getColor())
            .colorEn(material.getColorEn())
            .price(material.getPrice())
            .specialPrice(material.getSpecialPrice())
            .exclusivePrice(material.getExclusivePrice())
            .status(material.getStatus())
            .supplier(supplierConverter.toVo(material.getSupplier()))
            .supplierId(material.getSupplier() != null ? material.getSupplier().getId() : null)
            .customer(customerConverter.toVo(material.getCustomer()))
            .customerId(material.getCustomer() != null ? material.getCustomer().getId() : null)
            .build();
    }

    public Optional<MaterialVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialRepository.findById(id).map(this::toVo);
    }

    public MaterialVo toVo(Material material) {
        if (null == material) {
            return null;
        }
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        return MaterialVo.builder()
            .id(material.getId())
            .code(material.getCode())
            .category(material.getCategory())
            .type(material.getType())
            .path(material.getPath())
            .source(material.getSource())
            .supplierId(material.getSupplier().getId())
            .supplier(supplierConverter.toVo(material.getSupplier()))
            .customerId(Optional.ofNullable(material.getCustomer()).map(Customer::getId).orElse(null))
            .customer(customerConverter.toVo(material.getCustomer()))
            .supplierArticle(material.getSupplierArticle())
            .internalArticle(material.getInternalArticle())
            .customerArticle(material.getCustomerArticle())
            .purchaseUnit(material.getPurchaseUnit())
            .purchaseCurrency(material.getPurchaseCurrency())
            .baseUnit(material.getBaseUnit())
            .invoiceName(material.getInvoiceName())
            .invoiceNameEn(material.getInvoiceNameEn())
            .technique(material.getTechnique())
            .construction(material.getConstruction())
            .density(material.getDensity())
            .composition(material.getComposition())
            .compositionEn(material.getCompositionEn())
            .specification(material.getSpecification())
            .weight(material.getWeight())
            .conversionRate(material.getConversionRate())
            .minimumOrderQuantity(material.getMinimumOrderQuantity())
            .productionCycleDays(material.getProductionCycleDays())
            .remark(material.getRemark())
            .color(material.getColor())
            .colorEn(material.getColorEn())
            .price(material.getPrice())
            .specialPrice(material.getSpecialPrice())
            .exclusivePrice(material.getExclusivePrice())
            .status(material.getStatus())
            .build();
    }

}
