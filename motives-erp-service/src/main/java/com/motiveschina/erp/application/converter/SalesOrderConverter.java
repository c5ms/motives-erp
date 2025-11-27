package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.domain.order.SalesOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesOrderConverter {

    public SalesOrderDto toDto(SalesOrder order) {
        if (order == null) {
            return null;
        }
        return SalesOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .orderNo(order.getOrderNo())
            .orderDate(order.getOrderDate())
            .styleNo(order.getStyleNo())
            .orderType(order.getOrderType())
            .customerOrderNo(order.getCustomerOrderNo())
            .customerOrderItemNo(order.getCustomerOrderItemNo())
            .unitPrice(order.getUnitPrice())
            .deliveryDate(order.getDeliveryDate())
            .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .customerName(order.getCustomer() != null ? order.getCustomer().getName() : null)
            .productName(order.getProductName())
            .status(order.getStatus())
            .executionId(order.getExecutionId())
            .build();
    }
}

