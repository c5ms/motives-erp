package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderItemDto;
import com.motiveschina.erp.application.model.query.SalesOrderQuery;
import com.motiveschina.erp.application.service.support.ColorUtils;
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
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SalesOrderService {

    private final CustomerRepository customerRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final SalesOrderItemRepository salesOrderItemRepository;
    private final SalesOrderExecutionRepository salesOrderExecutionRepository;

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
        salesOrder.setUnitPrice(dto.getUnitPrice());
        salesOrder.setDeliveryDate(dto.getDeliveryDate());
        salesOrder.setDeliveryAddress(dto.getDeliveryAddress());
        salesOrder.setImage(dto.getImage());
        salesOrder.setQuotationId(dto.getQuotationId());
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
        salesOrder.setOrderBudgetStatus(OrderBudgetStatus.NONE);
        // 处理订单预算
        Optional.ofNullable(dto.getBudget()).ifPresent(budgetDto -> {
            var budget = SalesOrderBudget.builder()
                .managementFee(budgetDto.getProcessingFee())
                .materialFee(budgetDto.getMaterialFee())
                .shippingFee(budgetDto.getShippingFee())
                .processingFee(budgetDto.getProcessingFee())
                .otherFee(budgetDto.getOtherFee())
                .build()
                .calculateGP(salesOrder.getUnitPrice());
            salesOrder.setBudget(budget);
            salesOrder.setOrderBudgetStatus(OrderBudgetStatus.DRAFT);
        });
        salesOrder.tidyState();
        return salesOrderRepository.save(salesOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void batchSaveBudget(List<SalesOrderDto> salesOrderDtoList) {
        if (CollectionUtils.isEmpty(salesOrderDtoList)){
            return;
        }

        Long executionId = null;
        for (SalesOrderDto dto : salesOrderDtoList) {
            var salesOrder = salesOrderRepository.require(dto.getId());
            var budgetDto = dto.getBudget();
            var budget = SalesOrderBudget.of(budgetDto.getProcessingFee(), budgetDto.getMaterialFee(), budgetDto.getShippingFee(), budgetDto.getManagementFee(), budgetDto.getOtherFee());
            salesOrder.setBudget(budget);
            salesOrder.setOrderBudgetStatus(OrderBudgetStatus.DRAFT);
            salesOrderRepository.save(salesOrder);
            executionId = salesOrder.getExecutionId();
        }

        var execution = salesOrderExecutionRepository.require(executionId);
        var boundOrders = salesOrderRepository.findByExecutionId(execution.getId());
        // 更新预算状态
        execution.updateBudgetStatus(boundOrders);
        salesOrderExecutionRepository.save(execution);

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
}

