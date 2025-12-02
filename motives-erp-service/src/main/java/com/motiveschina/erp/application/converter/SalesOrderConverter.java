package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderItemDto;
import com.motiveschina.erp.application.model.dto.SalesOrderSampleDto;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.domain.order.SalesOrderSample;
import com.motiveschina.erp.domain.order.SalesOrderRepository;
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
public class SalesOrderConverter {

    private final SalesOrderRepository salesOrderRepository;
    private final CustomerRepository customerRepository;

    public Optional<SalesOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return salesOrderRepository.findById(id).map(this::toDto);
    }

    public SalesOrderDto toDto(SalesOrder salesOrder) {
        if (salesOrder == null) {
            return null;
        }
        return SalesOrderDto.builder()
            .id(salesOrder.getId())
            .version(salesOrder.getVersion())
            .orderNo(salesOrder.getOrderNo())
            .orderDate(salesOrder.getOrderDate())
            .styleNo(salesOrder.getStyleNo())
            .orderType(salesOrder.getOrderType())
            .customerOrderNo(salesOrder.getCustomerOrderNo())
            .customerOrderItemNo(salesOrder.getCustomerOrderItemNo())
            .budget(salesOrder.getBudget())
            .unitPrice(salesOrder.getUnitPrice())
            .deliveryDate(salesOrder.getDeliveryDate())
            .deliveryAddress(salesOrder.getDeliveryAddress())
            .image(salesOrder.getImage())
            .customerId(salesOrder.getCustomer() != null ? salesOrder.getCustomer().getId() : null)
            .customerName(salesOrder.getCustomer() != null ? salesOrder.getCustomer().getName() : null)
            .quotationId(salesOrder.getQuotationId())
            .executionId(salesOrder.getExecutionId())
            .productName(salesOrder.getProductName())
            .currency(salesOrder.getCurrency())
            .unit(salesOrder.getUnit())
            .sizes(salesOrder.getSizes())
            .colors(salesOrder.getColors())
            .totalQuantity(salesOrder.getTotalQuantity())
            .season(salesOrder.getSeason())
            .incoterms(salesOrder.getIncoterms())
            .paymentMethod(salesOrder.getPaymentMethod())
            .status(salesOrder.getStatus())
            .remark(salesOrder.getRemark())
            .items(toItemDtos(salesOrder.getItems()))
            .samples(toSampleDtos(salesOrder.getSamples()))
            .build();
    }

    private List<SalesOrderItemDto> toItemDtos(List<SalesOrderItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public SalesOrderItemDto toItemDto(SalesOrderItem item) {
        if (item == null) {
            return null;
        }
        return SalesOrderItemDto.builder()
            .id(item.getId())
            .color(item.getColor())
            .colorEn(item.getColorEn())
            .colorCode(item.getColorCode())
            .size(item.getSize())
            .quantity(item.getQuantity())
            .build();
    }

    private List<SalesOrderSampleDto> toSampleDtos(List<SalesOrderSample> samples) {
        if (samples == null || samples.isEmpty()) {
            return Collections.emptyList();
        }
        return samples.stream()
            .map(this::toSampleDto)
            .collect(Collectors.toList());
    }

    public SalesOrderSampleDto toSampleDto(SalesOrderSample sample) {
        if (sample == null) {
            return null;
        }
        return SalesOrderSampleDto.builder()
            .id(sample.getId())
            .name(sample.getName())
            .deliveryTime(sample.getDeliveryTime())
            .remark(sample.getRemark())
            .color(sample.getColor())
            .size(sample.getSize())
            .quantity(sample.getQuantity())
            .build();
    }
}

