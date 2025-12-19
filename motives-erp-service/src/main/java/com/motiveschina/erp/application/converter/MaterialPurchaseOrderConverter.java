package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseOrderDto;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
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
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);

        // 从采购项目中汇总款号
        String styleNo = null;
        var items = order.getItems();
        // 如果 items 未加载（lazy loading），尝试触发加载
        if (items != null) {
            try {
                items.size(); // 触发 lazy loading
            } catch (Exception e) {
                // 如果无法加载，则通过 Repository 查询
                items = materialPurchaseOrderRepository.findById(order.getId())
                    .map(MaterialPurchaseOrder::getItems)
                    .orElse(null);
            }
        }
        if (items != null && !items.isEmpty()) {
            styleNo = items.stream()
                .filter(item -> item.getSalesOrderId() != null)
                .map(item -> {
                    var salesOrderVo = salesOrderConverter.toVo(item.getSalesOrderId()).orElse(null);
                    return salesOrderVo != null ? salesOrderVo.getStyleNo() : null;
                })
                .filter(s -> s != null && !s.isEmpty())
                .distinct()
                .sorted()
                .collect(java.util.stream.Collectors.joining("、"));
        }

        return MaterialPurchaseOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .no(order.getNo())
            .supplierId(order.getSupplier() != null ? order.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(order.getSupplier() != null ? order.getSupplier().getId() : null).orElse(null))
            .deliveryDate(order.getDeliveryDate())
            .styleNo(styleNo)
            .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .customer(customerConverter.toVo(order.getCustomer() != null ? order.getCustomer().getId() : null).orElse(null))
            .taxRate(order.getTaxRate())
            .currency(order.getCurrency())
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

    public Optional<MaterialPurchaseOrderVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseOrderRepository.findById(id).map(this::toVo);
    }

    public MaterialPurchaseOrderVo toVo(MaterialPurchaseOrder order) {
        if (order == null) {
            return null;
        }
        return MaterialPurchaseOrderVo.builder()
            .id(order.getId())
            .no(order.getNo())
            .build();
    }
}

