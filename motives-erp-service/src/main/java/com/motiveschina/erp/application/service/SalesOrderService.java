package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderItemDto;
import com.motiveschina.erp.application.model.query.SalesOrderQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.order.*;
import com.motiveschina.erp.domain.shared.no.OrderType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SalesOrderService {

    private final SalesOrderRepository salesOrderRepository;
    private final SalesOrderItemRepository salesOrderItemRepository;
    private final CustomerRepository customerRepository;

    @Transactional(rollbackFor = Exception.class)
    public SalesOrder save(SalesOrderDto dto) {
        var salesOrder = Optional.ofNullable(dto.getId())
            .map(salesOrderRepository::require)
            .orElseGet(SalesOrder::new);

        var customer = customerRepository.require(dto.getCustomerId());
        if (salesOrder.isNew()) {
            salesOrder.setOrderNo(ServiceUtils.nextNo(OrderType.SALES_ORDER));
            salesOrder.setStatus(SalesOrderStatus.DRAFT);
        }
        salesOrder.setCustomer(customer);
        salesOrder.setOrderDate(dto.getOrderDate());
        salesOrder.setStyleNo(dto.getStyleNo());
        salesOrder.setOrderType(dto.getOrderType());
        salesOrder.setCustomerOrderNo(dto.getCustomerOrderNo());
        salesOrder.setCustomerOrderItemNo(dto.getCustomerOrderItemNo());
        salesOrder.setBudget(dto.getBudget());
        salesOrder.setUnitPrice(dto.getUnitPrice());
        salesOrder.setDeliveryDate(dto.getDeliveryDate());
        salesOrder.setDeliveryAddress(dto.getDeliveryAddress());
        salesOrder.setImage(dto.getImage());
        salesOrder.setQuotationId(dto.getQuotationId());
        salesOrder.setExecutionId(dto.getExecutionId());
        salesOrder.setProductName(dto.getProductName());
        salesOrder.setCurrency(dto.getCurrency());
        salesOrder.setFirstSampleDeliveryDate(dto.getFirstSampleDeliveryDate());
        salesOrder.setShipSampleDeliveryDate(dto.getShipSampleDeliveryDate());
        salesOrder.setShipSampleQuantity(dto.getShipSampleQuantity());
        salesOrder.setShipSampleRemark(dto.getShipSampleRemark());
        salesOrder.setUnit(dto.getUnit());
        salesOrder.setSizes(dto.getSizes());
        salesOrder.setColors(dto.getColors());
        salesOrder.setSeason(dto.getSeason());
        salesOrder.setIncoterms(dto.getIncoterms());
        salesOrder.setPaymentMethod(dto.getPaymentMethod());
        salesOrder.setRemark(dto.getRemark());

        salesOrder = salesOrderRepository.save(salesOrder);

        SalesOrder finalSalesOrder = salesOrder;
        var savedItems = Optional.ofNullable(dto.getItems()).orElseGet(Collections::emptyList).stream().map(itemDto -> {
            var item = Optional.ofNullable(itemDto.getId()).flatMap(salesOrderItemRepository::findById)
                .orElseGet(SalesOrderItem::new);
            item.setSalesOrder(finalSalesOrder);
            item.setColor(itemDto.getColor());
            item.setColorEn(itemDto.getColorEn());
            item.setColorCode(itemDto.getColorCode());
            item.setSize(itemDto.getSize());
            item.setQuantity(itemDto.getQuantity());
            return salesOrderItemRepository.save(item);
        }).collect(Collectors.toCollection(ArrayList::new));
        salesOrder.setItems(savedItems);

        var totalQuantity = savedItems.stream()
            .mapToInt(SalesOrderItem::getQuantity)
            .sum();
        salesOrder.setTotalQuantity(totalQuantity);

        return salesOrderRepository.save(salesOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var salesOrder = salesOrderRepository.require(id);
        AssertionUtils.must(salesOrder.getStatus() == SalesOrderStatus.DRAFT, SalesOrder.INVALID_STATUS);
        salesOrderRepository.delete(salesOrder);
    }

    @Transactional(readOnly = true)
    public Page<SalesOrder> query(SalesOrderQuery query, Pageable pageable) {
        var filter = SalesOrderFilter.builder()
            .orderNo(query.getOrderNo())
            .styleNo(query.getStyleNo())
            .customerOrderNo(query.getCustomerOrderNo())
            .customerId(query.getCustomerId())
            .orderType(query.getOrderType())
            .status(query.getStatus())
            .build();
        return salesOrderRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public Page<SalesOrder> querySalesOrders(SalesOrderQuery query, Pageable pageable) {
        return query(query, pageable);
    }

    @Transactional(readOnly = true)
    public List<SalesOrder> listSalesOrders(SalesOrderQuery query, Sort sort) {
        var filter = SalesOrderFilter.builder()
            .orderNo(query.getOrderNo())
            .styleNo(query.getStyleNo())
            .customerOrderNo(query.getCustomerOrderNo())
            .customerId(query.getCustomerId())
            .orderType(query.getOrderType())
            .status(query.getStatus())
            .build();
        return salesOrderRepository.query(filter, sort);
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrder submit(Long id) {
        var salesOrder = salesOrderRepository.require(id);
        salesOrder.setStatus(SalesOrderStatus.ENABLED);
        return salesOrderRepository.save(salesOrder);
    }
}

