package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ProductionOrderDto;
import com.motiveschina.erp.application.model.query.ProductionOrderQuery;
import com.motiveschina.erp.application.service.support.ProductionPlanManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.plan.production.ProductionPlan;
import com.motiveschina.erp.domain.plan.production.ProductionPlanRepository;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleStatus;
import com.motiveschina.erp.domain.production.*;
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
public class ProductionOrderService {

    private final ProductionOrderRepository productionOrderRepository;
    private final FactoryRepository factoryRepository;
    private final ProductionPlanManager productionPlanManager;
    private final ProductionPlanRepository productionPlanRepository;

    @Transactional(rollbackFor = Exception.class)
    public ProductionOrder save(ProductionOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(productionOrderRepository::require)
            .orElseGet(ProductionOrder::new);

        var factory = factoryRepository.require(dto.getFactoryId());
        order.setFactory(factory);

        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(NoType.PRODUCTION_ORDER));
            order.setStatus(ProductionOrderStatus.DRAFT);
            order.setProductionMode(Optional.ofNullable(dto.getProductionMode()).orElse(ProductionMode.OUTSOURCING));
            order.setType(Optional.ofNullable(dto.getType()).orElse(ProductionOrderType.SALES_ORDER));
        }

        order.setDeliveryDate(dto.getDeliveryDate());
        order.setRemark(dto.getRemark());

        if (dto.getUnitPrice() != null) {
            order.getFee().setUnitPrice(dto.getUnitPrice());
        }

        return productionOrderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Page<ProductionOrder> query(ProductionOrderQuery query, Pageable pageable) {
        var filter = ProductionOrderFilter.builder()
            .factoryId(query.getFactoryId())
            .status(query.getStatus())
            .type(query.getType())
            .productionMode(query.getProductionMode())
            .build();
        return productionOrderRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionOrder submit(Long id) {
        var order = productionOrderRepository.require(id);
        order.submit();
        productionOrderRepository.save(order);
        productionPlanManager.schedule(order);
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = productionOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == ProductionOrderStatus.DRAFT, ProductionOrder.INVALID_STATUS);
        productionOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<ProductionOrderItem> addItemsFromPlans(Long orderId, List<Long> planIds) {
        var order = productionOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ProductionOrderStatus.DRAFT, ProductionOrder.INVALID_STATUS);
        var saved = new ArrayList<ProductionOrderItem>();
        for (Long planId : planIds) {
            var plan = productionPlanRepository.require(planId);
            var existingItem = order.getItems().stream()
                .filter(item -> item.getProductionPlanId().equals(planId))
                .findFirst();
            if (existingItem.isPresent()) {
                continue;
            }
            var item = new ProductionOrderItem();
            item.setProductionOrder(order);
            item.setProductionPlanId(plan.getId());
            item.setSalesOrderId(plan.getSalesOrderId());

            for (var requirement : plan.getItems()) {
                var schedulePending = requirement.getProgress().getSchedulePending();
                if (schedulePending == null || schedulePending <= 0) {
                    continue;
                }
                var detail = new ProductionOrderDetail();
                detail.setProductionOrderItem(item);
                detail.setProductionRequirementId(requirement.getId());
                detail.setSalesOrderId(plan.getSalesOrderId());
                detail.setSalesOrderItemId(requirement.getSalesOrderItemId());
                detail.setQuantity(java.math.BigDecimal.valueOf(schedulePending));
                item.getDetails().add(detail);
            }

            order.getItems().add(item);
            saved.add(item);
        }
        productionOrderRepository.save(order);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<ProductionOrderItem> listItems(Long orderId) {
        var order = productionOrderRepository.require(orderId);
        return order.getItems();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(List<Long> itemIds) {
        var orders = productionOrderRepository.findAll();
        for (var order : orders) {
            var itemsToRemove = order.getItems().stream()
                .filter(item -> itemIds.contains(item.getId()))
                .toList();
            if (!itemsToRemove.isEmpty()) {
                order.getItems().removeAll(itemsToRemove);
                productionOrderRepository.save(order);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionOrderItem saveItem(com.motiveschina.erp.application.model.dto.ProductionOrderItemDto itemDto) {
        var order = productionOrderRepository.require(itemDto.getProductionOrderId());
        AssertionUtils.must(order.getStatus() == ProductionOrderStatus.DRAFT, ProductionOrder.INVALID_STATUS);
        var item = order.getItems().stream()
            .filter(i -> i.getId().equals(itemDto.getId()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("加工项不存在"));
        
        if (itemDto.getDetails() != null) {
            for (var detailDto : itemDto.getDetails()) {
                var detail = item.getDetails().stream()
                    .filter(d -> d.getId().equals(detailDto.getId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("加工明细不存在"));
                if (detailDto.getQuantity() != null) {
                    detail.setQuantity(detailDto.getQuantity());
                }
            }
        }
        
        productionOrderRepository.save(order);
        return item;
    }

    @Transactional(readOnly = true)
    public List<ProductionPlan> listAvailableProductionPlans(Long orderId) {
        var order = productionOrderRepository.require(orderId);
        var allPlans = productionPlanRepository.findByScheduleStatus(ProductionScheduleStatus.PENDING);
        var existingPlanIds = order.getItems().stream()
            .map(ProductionOrderItem::getProductionPlanId)
            .toList();
        return allPlans.stream()
            .filter(plan -> !existingPlanIds.contains(plan.getId()))
            .toList();
    }

}
