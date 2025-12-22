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
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        var materialPurchaseOrderConverter = SpringUtil.getBean(MaterialPurchaseOrderConverter.class);
        return MaterialPurchaseHistoryDto.builder()
            .id(history.getId())
            .supplier(supplierConverter.toVo(history.getSupplier() != null ? history.getSupplier().getId() : null).orElse(null))
            .supplierMaterial(history.getSupplierMaterial() != null ? supplierMaterialConverter.toVo(history.getSupplierMaterial()) : null)
            .materialRequirementId(history.getMaterialRequirementId())
            .materialPurchaseOrder(materialPurchaseOrderConverter.toVo(history.getMaterialPurchaseOrder() != null ? history.getMaterialPurchaseOrder().getId() : null).orElse(null))
            .materialPurchaseItemId(history.getMaterialPurchaseItem() != null ? history.getMaterialPurchaseItem().getId() : null)
            .materialPurchaseDetailId(history.getMaterialPurchaseDetail() != null ? history.getMaterialPurchaseDetail().getId() : null)
            .salesOrderId(history.getSalesOrderId())
            .salesOrder(salesOrderConverter.toVo(history.getSalesOrderId()).orElse(null))
            .salesOrderItemId(history.getSalesOrderItemId())
            .salesOrderItem(salesOrderConverter.toItemVo(history.getSalesOrderItemId()).orElse(null))
            .quantity(history.getQuantity())
            .unitPrice(history.getUnitPrice())
            .purchaseType(history.getPurchaseType())
            .purpose(history.getPurpose())
            .currency(history.getCurrency())
            .contractNo(history.getContractNo() != null ? history.getContractNo().toString() : null)
            .customContractNo(history.getCustomContractNo())
            .purchaseDate(history.getPurchaseDate())
            .build();
    }
}
