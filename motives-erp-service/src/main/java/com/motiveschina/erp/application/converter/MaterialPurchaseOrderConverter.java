package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseOrderDto;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseOrderConverter {

    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;

    public Optional<MaterialPurchaseOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseOrderRepository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseOrderDto toDto(MaterialPurchaseOrder order) {
        if (order == null) {
            return null;
        }

        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var materialPurchaseContractConverter = SpringUtil.getBean(MaterialPurchaseContractConverter.class);

        return MaterialPurchaseOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .no(order.getNo())
            .supplierId(order.getSupplier() != null ? order.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(order.getSupplier() != null ? order.getSupplier().getId() : null).orElse(null))
            .deliveryDate(order.getDeliveryDate())
            .styleNo(order.getStyleNo())
            .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .customer(customerConverter.toVo(order.getCustomer() != null ? order.getCustomer().getId() : null).orElse(null))
            .taxRate(order.getTaxRate())
            .currency(order.getCurrency())
            .paymentMethod(order.getPaymentMethod())
            .purchaseType(order.getPurchaseType())
            .materialCategory(order.getMaterialCategory())
            .quantity(order.getQuantity())
            .purpose(order.getPurpose())
            .remark(order.getRemark())
            .status(order.getStatus())
            .totalAmountWithTax(order.getMaterialPurchaseOrderFee() != null ? order.getMaterialPurchaseOrderFee().getTotalAmountWithTax() : null)
            .totalAmount(order.getMaterialPurchaseOrderFee() != null ? order.getMaterialPurchaseOrderFee().getTotalAmount() : null)
            .taxAmount(order.getMaterialPurchaseOrderFee() != null ? order.getMaterialPurchaseOrderFee().getTaxAmount() : null)
            .materialPurchaseContract(materialPurchaseContractConverter.toDto(order.getMaterialPurchaseContract()))
            .createAt(order.getCreateAt())
            .updateAt(order.getUpdateAt())
            .build();
    }
}

