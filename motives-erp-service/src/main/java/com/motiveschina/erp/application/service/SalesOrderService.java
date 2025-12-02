package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderItemDto;
import com.motiveschina.erp.application.model.query.SalesOrderQuery;
import com.motiveschina.erp.application.service.support.ColorUtils;
import com.motiveschina.erp.application.service.support.SalesOrderTemplate;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.application.service.support.SizeUtils;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.order.*;
import com.motiveschina.erp.domain.shared.no.OrderType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.motiveschina.erp.application.model.dto.SalesOrderItemDto;
import com.motiveschina.erp.application.model.dto.SalesOrderSampleDto;

@Service
@RequiredArgsConstructor
public class SalesOrderService {

    private final CustomerRepository customerRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final SalesOrderItemRepository salesOrderItemRepository;
    private final SalesOrderSampleRepository salesOrderSampleRepository;
    private final SalesOrderExecutionRepository salesOrderExecutionRepository;
    private final SalesOrderTemplate salesOrderTemplate;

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
        salesOrder.setProductName(dto.getProductName());
        salesOrder.setCurrency(dto.getCurrency());
        salesOrder.setUnit(dto.getUnit());
        salesOrder.setSizes(dto.getSizes());
        salesOrder.setColors(dto.getColors());
        salesOrder.setSeason(dto.getSeason());
        salesOrder.setIncoterms(dto.getIncoterms());
        salesOrder.setPaymentMethod(dto.getPaymentMethod());
        salesOrder.setRemark(dto.getRemark());

        salesOrder.tidyState();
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

    @Transactional(rollbackFor = Exception.class)
    public SalesOrder submit(Long id) {
        var salesOrder = salesOrderRepository.require(id);
        salesOrder.setStatus(SalesOrderStatus.EFFECTIVE);
        return salesOrderRepository.save(salesOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<SalesOrderItem> saveItems(Long orderId, List<SalesOrderItemDto> itemDtos) {
        var salesOrder = salesOrderRepository.require(orderId);
        var saved = new ArrayList<SalesOrderItem>();

        for (SalesOrderItemDto dto : itemDtos) {
            var item = Optional.ofNullable(dto.getId())
                .flatMap(salesOrder::findItem)
                .orElseGet(salesOrder::createNewItem);

            item.setColor(ColorUtils.normalizeChineseColor(dto.getColor()));
            item.setColorEn(ColorUtils.normalizeEnglishColor(dto.getColorEn()));
            item.setColorCode(ColorUtils.normalizeColorCode(dto.getColorCode()));
            item.setSize(SizeUtils.normalizeAndUpperCase(dto.getSize()));
            item.setQuantity(dto.getQuantity());

            saved.add(item);
            salesOrderItemRepository.save(item);
        }

        // todo 整理订单状态方法
        salesOrder.tidyState();
        salesOrderRepository.save(salesOrder);


        // 更新执行计划相关属性
        if (null != salesOrder.getExecutionId()) {
            var execution = salesOrderExecutionRepository.require(salesOrder.getExecutionId());
            var boundOrders = salesOrderRepository.findByExecutionId(execution.getId());
            execution.update(boundOrders);
            salesOrderExecutionRepository.save(execution);
        }

        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(Long orderId, List<Long> itemIds) {
        var salesOrder = salesOrderRepository.require(orderId);
        salesOrder.removeItems(itemIds);

        salesOrder.tidyState();
        salesOrderRepository.save(salesOrder);

        // 更新执行计划相关属性
        if (null != salesOrder.getExecutionId()) {
            var execution = salesOrderExecutionRepository.require(salesOrder.getExecutionId());
            var boundOrders = salesOrderRepository.findByExecutionId(execution.getId());
            execution.update(boundOrders);
            salesOrderExecutionRepository.save(execution);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public List<SalesOrderSample> saveSamples(Long orderId, List<SalesOrderSampleDto> sampleDtos) {
        var salesOrder = salesOrderRepository.require(orderId);
        var saved = new ArrayList<SalesOrderSample>();

        for (SalesOrderSampleDto dto : sampleDtos) {
            var sample = Optional.ofNullable(dto.getId())
                .flatMap(salesOrder::findSample)
                .orElseGet(salesOrder::createNewSample);

            sample.setName(dto.getName());
            sample.setDeliveryTime(dto.getDeliveryTime());
            sample.setRemark(dto.getRemark());
            sample.setColor(dto.getColor());
            sample.setSize(SizeUtils.normalizeAndUpperCase(dto.getSize()));
            sample.setQuantity(dto.getQuantity());

            saved.add(sample);
            salesOrderSampleRepository.save(sample);
        }

        salesOrderRepository.save(salesOrder);

        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSamples(Long orderId, List<Long> sampleIds) {
        var salesOrder = salesOrderRepository.require(orderId);
        salesOrder.removeSamples(sampleIds);
        salesOrderRepository.save(salesOrder);
    }
}

