package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseHistoryDto;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseHistory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseHistoryConverter {

    public MaterialPurchaseHistoryDto toDto(MaterialPurchaseHistory history) {
        if (history == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);
        var contractConverter = SpringUtil.getBean(MaterialPurchaseContractConverter.class);
        return MaterialPurchaseHistoryDto.builder()
            .id(history.getId())
            .material(history.getMaterial() != null ? materialConverter.toVo(history.getMaterial()) : null)
            .supplier(supplierConverter.toVo(history.getSupplier() != null ? history.getSupplier().getId() : null).orElse(null))
            .supplierMaterial(history.getSupplierMaterial() != null ? supplierMaterialConverter.toVo(history.getSupplierMaterial()) : null)
            .quantity(history.getQuantity())
            .unitPrice(history.getUnitPrice())
            .currency(history.getCurrency())
            .contract(history.getContract() != null ? contractConverter.toVo(history.getContract()) : null)
            .purchaseDate(history.getPurchaseDate())
            .build();
    }
}
