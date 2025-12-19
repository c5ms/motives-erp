package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderItemDto;
import com.motiveschina.erp.application.model.dto.SalesOrderSampleDto;
import com.motiveschina.erp.application.model.query.SalesOrderQuery;
import com.motiveschina.erp.application.service.support.*;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.order.*;
import com.motiveschina.erp.domain.order.event.SalesOrderItemChangeEvent;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SalesOrderService {

    private final CustomerRepository customerRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final QuotationRepository quotationRepository;
    private final SalesOrderItemRepository salesOrderItemRepository;
    private final StyleManager styleManager;
    private final ProductionPlanManager productionPlanManager;
    private final DeliveryPlanManager deliveryPlanManager;

    @Transactional(rollbackFor = Exception.class)
    public SalesOrder save(SalesOrderDto dto) {
        var salesOrder = Optional.ofNullable(dto.getId()).map(salesOrderRepository::require).orElseGet(SalesOrder::new);

        salesOrder.setCustomer(customerRepository.require(dto.getCustomerId()));
        salesOrder.setOrderDate(dto.getOrderDate());
        salesOrder.setStyleNo(dto.getStyleNo());
        salesOrder.setStyleDescription(dto.getStyleDescription());
        salesOrder.setOrderType(dto.getOrderType());
        salesOrder.setCustomerOrderNo(dto.getCustomerOrderNo());
        salesOrder.setCustomerOrderItemNo(dto.getCustomerOrderItemNo());
        salesOrder.setUnitPrice(dto.getUnitPrice());
        salesOrder.setDeliveryDate(dto.getDeliveryDate());
        salesOrder.setDeliveryAddress(dto.getDeliveryAddress());
        salesOrder.setImage(dto.getImage());
        salesOrder.setProductName(dto.getProductName());
        salesOrder.setCurrency(dto.getCurrency());
        salesOrder.setUnit(dto.getUnit());
        salesOrder.setSizes(dto.getSizes());
        salesOrder.setColors(dto.getColors());
        salesOrder.setSeason(dto.getSeason());
        salesOrder.setIncoterms(dto.getIncoterms());
        salesOrder.setPaymentMethod(dto.getPaymentMethod());
        salesOrder.setRemark(dto.getRemark());
        //新创建的订单初始化的属性
        if (salesOrder.isNew()) {
            salesOrder.setNo(ServiceUtils.nextNo(NoType.SALES_ORDER));
            salesOrder.setStatus(SalesOrderStatus.DRAFT);
            salesOrder.setQuotationStatus(SalesOrderQuotationStatus.PENDING);
            salesOrder.setBudgetStatus(SalesOrderBudgetStatus.PENDING);
            salesOrder.setScheduleStatus(SalesOrderScheduleStatus.PENDING);
            //复制订单时item同步
            if (!dto.getItems().isEmpty()) {
                for (SalesOrderItemDto dt : dto.getItems()) {
                    var item = salesOrder.createNewItem();
                    item.setType(SalesOrderItemType.PRODUCT);
                    item.setColor(ColorUtils.normalizeChineseColor(dt.getColor()));
                    item.setColorEn(ColorUtils.normalizeEnglishColor(dt.getColorEn()));
                    item.setColorCode(ColorUtils.normalizeColorCode(dt.getColorCode()));
                    item.setSize(SizeUtils.normalizeAndUpperCase(dt.getSize()));
                    item.setOriginalQuantity(dt.getOriginalQuantity());
                    item.setCuttingQuantity(dt.getCuttingQuantity());
                    item.setRemark(dt.getRemark());
                    item.setIsCharge(Boolean.TRUE);
                    //计算数量和裁剪率
                    item.calculateQuantityAndRate();
                }
            }
        }
        if (!salesOrder.isNew()) {
            if (null != dto.getQuotationId()) {
                var quotation = quotationRepository.require(dto.getQuotationId());
                quotation.findItem(dto.getQuotationItemId()).ifPresent(salesOrder::applyQuotation);
            }
        }

        styleManager.registerStyle(salesOrder.getCustomer(), salesOrder.getStyleNo());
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
            .no(query.getNo())
            .styleNo(query.getStyleNo())
            .customerOrderNo(query.getCustomerOrderNo())
            .customerId(query.getCustomerId())
            .orderType(query.getOrderType())
            .status(query.getStatus())
            .build();
        return salesOrderRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrder submit(Long id) {
        var salesOrder = salesOrderRepository.require(id);
        salesOrder.submit();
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

            item.setType(SalesOrderItemType.PRODUCT);
            item.setColor(ColorUtils.normalizeChineseColor(dto.getColor()));
            item.setColorEn(ColorUtils.normalizeEnglishColor(dto.getColorEn()));
            item.setColorCode(ColorUtils.normalizeColorCode(dto.getColorCode()));
            item.setSize(SizeUtils.normalizeAndUpperCase(dto.getSize()));
            item.setOriginalQuantity(dto.getOriginalQuantity());
            item.setCuttingQuantity(dto.getCuttingQuantity());
            item.setRemark(dto.getRemark());
            item.setIsCharge(Boolean.TRUE);
            //计算数量和裁剪率
            item.calculateQuantityAndRate();

            saved.add(item);
            salesOrderItemRepository.save(item);
        }

        ServiceUtils.publishServiceEvent(SalesOrderItemChangeEvent.changed(salesOrder, saved));

        //更新色码用量汇总
        salesOrder.tidyState();
        salesOrderRepository.save(salesOrder);
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(Long orderId, List<Long> itemIds) {
        var salesOrder = salesOrderRepository.require(orderId);
        var removed = salesOrder.removeItems(itemIds);
        salesOrder.tidyState();
        salesOrderRepository.save(salesOrder);

        ServiceUtils.publishServiceEvent(SalesOrderItemChangeEvent.deleted(salesOrder, removed));
    }

    @Transactional(rollbackFor = Exception.class)
    public List<SalesOrderItem> saveSamples(Long orderId, List<SalesOrderSampleDto> sampleDtos) {
        var salesOrder = salesOrderRepository.require(orderId);
        var saved = new ArrayList<SalesOrderItem>();

        for (SalesOrderSampleDto dto : sampleDtos) {
            var item = Optional.ofNullable(dto.getId())
                .flatMap(salesOrder::findItem)
                .orElseGet(salesOrder::createNewItem);

            item.setType(SalesOrderItemType.SAMPLE);
            item.setName(dto.getName());
            item.setDeliveryTime(dto.getDeliveryTime());
            item.setRemark(dto.getRemark());
            item.setColor(dto.getColor());
            item.setSize(SizeUtils.normalizeAndUpperCase(dto.getSize()));
            item.setOriginalQuantity(dto.getOriginalQuantity());
            item.setIsCharge(dto.getIsCharge() == null ? Boolean.FALSE : dto.getIsCharge());
            //样品没有裁剪数量 总数 = 数量
            item.setTotalQuantity(dto.getOriginalQuantity());

            saved.add(item);
            salesOrderItemRepository.save(item);
        }

        ServiceUtils.publishServiceEvent(SalesOrderItemChangeEvent.changed(salesOrder, saved));

        //更新色码用量汇总
        salesOrder.tidyState();
        salesOrderRepository.save(salesOrder);

        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSamples(Long orderId, List<Long> sampleIds) {
        var salesOrder = salesOrderRepository.require(orderId);
        var removed = salesOrder.removeItems(sampleIds);
        //更新色码用量汇总
        salesOrder.tidyState();
        salesOrderRepository.save(salesOrder);

        ServiceUtils.publishServiceEvent(SalesOrderItemChangeEvent.deleted(salesOrder, removed));
    }

    @Transactional(rollbackFor = Exception.class)
    public SalesOrder applyProductionPlan(Long id) {
        var salesOrder = salesOrderRepository.require(id);
        productionPlanManager.planFor(salesOrder);
        return salesOrderRepository.save(salesOrder);
    }
}

