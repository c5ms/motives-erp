package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPriceDto;
import com.motiveschina.erp.domain.common.material.MaterialPrice;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPriceConverter {

    public MaterialPriceDto toDto(MaterialPrice price) {
        if (price == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var material = price.getMaterial();
        return MaterialPriceDto.builder()
            .id(price.getId())
            .materialId(material != null ? material.getId() : null)
            .price(price.getPrice())
            .specialPrice(price.getSpecialPrice())
            .exclusive(price.getExclusive())
            .customerId(price.getCustomer() != null ? price.getCustomer().getId() : null)
            .status(price.getStatus())
            .enabledDate(price.getEnabledDate())
            .registerDate(price.getRegisterDate())
            .material(material != null ? materialConverter.toVo(material) : null)
            .supplier(material != null && material.getSupplier() != null ? supplierConverter.toVo(material.getSupplier()) : null)
            .customer(price.getCustomer() != null ? customerConverter.toVo(price.getCustomer()) : null)
            .build();
    }
}
