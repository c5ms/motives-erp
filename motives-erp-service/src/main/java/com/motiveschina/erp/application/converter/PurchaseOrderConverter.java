package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseOrderDto;
import com.motiveschina.erp.application.model.dto.PurchaseOrderItemDto;
import com.motiveschina.erp.domain.purchase.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseOrderConverter {

    private final PurchaseOrderRepository purchaseOrderRepository;

    public Optional<PurchaseOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return purchaseOrderRepository.findById(id).map(this::toDto);
    }

    public PurchaseOrderDto toDto(PurchaseOrder purchaseOrder) {
        if (purchaseOrder == null) {
            return null;
        }

        var materialRequirementConverter = SpringUtil.getBean(MaterialRequirementConverter.class);
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);

        return PurchaseOrderDto.builder()
            .id(purchaseOrder.getId())
            .version(purchaseOrder.getVersion())
            .no(purchaseOrder.getNo())
            .materialCategory(purchaseOrder.getMaterialCategory())
            .type(purchaseOrder.getType())
            .status(purchaseOrder.getStatus())
            .departmentId(purchaseOrder.getDepartmentId())
            .customer(customerConverter.toVo(purchaseOrder.getCustomer() != null ? purchaseOrder.getCustomer().getId() : null).orElse(null))
            .styleNo(purchaseOrder.getStyleNo())
            .remark(purchaseOrder.getRemark())
            .items(toItemDtos(purchaseOrder.getItems(), materialRequirementConverter, materialConverter, supplierConverter, supplierMaterialConverter))
            .createAt(purchaseOrder.getCreateAt())
            .updateAt(purchaseOrder.getUpdateAt())
            .build();
    }

    private List<PurchaseOrderItemDto> toItemDtos(List<com.motiveschina.erp.domain.purchase.PurchaseOrderItem> items,
                                                  MaterialRequirementConverter materialRequirementConverter,
                                                  MaterialConverter materialConverter,
                                                  SupplierConverter supplierConverter,
                                                  SupplierMaterialConverter supplierMaterialConverter) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }

        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);

        return items.stream()
            .map(item -> PurchaseOrderItemDto.builder()
                .id(item.getId())
                .salesOrder(salesOrderConverter.toVo(item.getRequirement().getOrderId()).orElse(null))
                .salesOrderItem(salesOrderConverter.toItemVo(item.getRequirement().getOrderItemId()).orElse(null))
                .requirement(materialRequirementConverter.toVo(item.getRequirement()))
                .material(materialConverter.toVo(item.getMaterial() != null ? item.getMaterial().getId() : null).orElse(null))
                .supplier(supplierConverter.toVo(item.getSupplier() != null ? item.getSupplier().getId() : null).orElse(null))
                .supplierMaterial(supplierMaterialConverter.toVo(item.getSupplierMaterial()))
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .amount(item.getAmount())
                .type(item.getType())
                .remark(item.getRemark())
                .build())
            .collect(Collectors.toList());
    }
}
