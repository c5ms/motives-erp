package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseShipmentItemDto;
import com.motiveschina.erp.domain.purchase.PurchaseShipmentItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseShipmentItemConverter {

    public PurchaseShipmentItemDto toDto(PurchaseShipmentItem item) {
        if (item == null) {
            return null;
        }

        var purchaseContractItemConverter = SpringUtil.getBean(PurchaseContractItemConverter.class);
        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);

        return PurchaseShipmentItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .purchaseShipmentId(item.getPurchaseShipment() != null ? item.getPurchaseShipment().getId() : null)
            .purchaseContractItemId(item.getPurchaseContractItem() != null ? item.getPurchaseContractItem().getId() : null)
            .purchaseContractItem(purchaseContractItemConverter.toVo(item.getPurchaseContractItem()))
            .supplierMaterialId(item.getSupplierMaterial() != null ? item.getSupplierMaterial().getId() : null)
            .supplierMaterial(supplierMaterialConverter.toVo(item.getSupplierMaterial()))
            .qty(item.getQty())
            .remark(item.getRemark())
            .build();
    }
}

