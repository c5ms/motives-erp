package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemDto;
import com.motiveschina.erp.domain.purchasev2.PurchaseContractItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseContractItemConverter {

    public PurchaseContractItemDto toDto(PurchaseContractItem item) {
        if (item == null) {
            return null;
        }

        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);

        return PurchaseContractItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .purchaseContractId(item.getContract() != null ? item.getContract().getId() : null)
            .supplierMaterialId(item.getSupplierMaterial() != null ? item.getSupplierMaterial().getId() : null)
            .supplierMaterial(item.getSupplierMaterial() != null ? supplierMaterialConverter.toVo(item.getSupplierMaterial()) : null)
            .quantity(item.getQuantity())
            .price(item.getPrice())
            .unitLabel(item.getUnitLabel())
            .totalAmountWithTax(item.getPurchaseFee() != null ? item.getPurchaseFee().getTotalAmountWithTax() : null)
            .totalAmount(item.getPurchaseFee() != null ? item.getPurchaseFee().getTotalAmount() : null)
            .taxAmount(item.getPurchaseFee() != null ? item.getPurchaseFee().getTaxAmount() : null)
            .build();
    }
}

