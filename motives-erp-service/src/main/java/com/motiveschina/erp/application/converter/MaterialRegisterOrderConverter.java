package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialRegisterOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialRegisterOrderItemDto;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrder;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrderItem;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrderRepository;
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
public class MaterialRegisterOrderConverter {

    private final MaterialRegisterOrderRepository materialRegisterOrderRepository;

    public Optional<MaterialRegisterOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialRegisterOrderRepository.findByIdWithItems(id).map(this::toDto);
    }

    public MaterialRegisterOrderDto toDto(MaterialRegisterOrder order) {
        if (order == null) {
            return null;
        }
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var items = order.getItems() == null ? Collections.<MaterialRegisterOrderItemDto>emptyList()
            : order.getItems().stream().map(this::toItemDto).collect(Collectors.toList());
        return buildDto(order, supplierConverter, customerConverter, items);
    }

    public MaterialRegisterOrderDto toSimpleDto(MaterialRegisterOrder order) {
        if (order == null) {
            return null;
        }
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        return buildDto(order, supplierConverter, customerConverter, Collections.emptyList());
    }

    private MaterialRegisterOrderDto buildDto(MaterialRegisterOrder order,
                                              SupplierConverter supplierConverter, CustomerConverter customerConverter,
                                              List<MaterialRegisterOrderItemDto> items) {
        return MaterialRegisterOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .no(order.getNo())
            .status(order.getStatus())
            .category(order.getCategory())
            .type(order.getType())
            .path(order.getPath())
            .nature(order.getNature())
            .supplierArticle(order.getSupplierArticle())
            .customerArticle(order.getCustomerArticle())
            .source(order.getSource())
            .purchaseUnit(order.getPurchaseUnit())
            .purchaseCurrency(order.getPurchaseCurrency())
            .baseUnit(order.getBaseUnit())
            .invoiceName(order.getInvoiceName())
            .technique(order.getTechnique())
            .construction(order.getConstruction())
            .density(order.getDensity())
            .composition(order.getComposition())
            .compositionEn(order.getCompositionEn())
            .invoiceNameEn(order.getInvoiceNameEn())
            .weight(order.getWeight())
            .conversionRate(order.getConversionRate())
            .minimumOrderQuantity(order.getMinimumOrderQuantity())
            .productionCycleDays(order.getProductionCycleDays())
            .remark(order.getRemark())
            .items(items)
            .supplier(order.getSupplier() != null ? supplierConverter.toVo(order.getSupplier()) : null)
            .supplierId(order.getSupplier() != null ? order.getSupplier().getId() : null)
            .customer(order.getCustomer() != null ? customerConverter.toVo(order.getCustomer()) : null)
            .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .build();
    }

    public MaterialRegisterOrderItemDto toItemDto(MaterialRegisterOrderItem item) {
        if (item == null) {
            return null;
        }
        return MaterialRegisterOrderItemDto.builder()
            .id(item.getId())
            .specification(item.getSpecification())
            .color(item.getColor())
            .colorEn(item.getColorEn())
            .price(item.getPrice())
            .specialPrice(item.getSpecialPrice())
            .exclusivePrice(item.getExclusivePrice())
            .internalArticle(item.getInternalArticle())
            .materialId(item.getMaterialId())
            .build();
    }
}
