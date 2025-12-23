package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.domain.plan.delivery.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryPlanManager {

    private final DeliveryPlanRepository deliveryPlanRepository;
    private final DeliveryScheduleRepository deliveryScheduleRepository;

    public void planFor(SalesOrder order) {
        if (!order.isEffective()) {
            return;
        }

        var customer = order.getCustomer();
        var styleNo = order.getStyleNo();

        var plan = deliveryPlanRepository
            .findBySalesOrderId(order.getId())
            .orElseGet(DeliveryPlan::create);

        var items = new ArrayList<DeliveryPlanItem>();
        order.getItems().stream()
            .map(this::createPlanItem)
            .filter(Objects::nonNull)
            .filter(item -> item.getQuantity().getDemandQty().compareTo(BigDecimal.ZERO) > 0)
            .forEach(items::add);

        plan.forSalesOrder(customer, styleNo, order.getId());
        plan.mergeItems(items);

        if (plan.getItems().isEmpty()) {
            deliveryPlanRepository.delete(plan);
        } else {
            deliveryPlanRepository.save(plan);
        }
    }

    private DeliveryPlanItem createPlanItem(SalesOrderItem salesOrderItem) {
        var orderQuantity = salesOrderItem.getTotalQuantity();
        if (orderQuantity == null || orderQuantity <= 0) {
            return null;
        }
        var demandQty = BigDecimal.valueOf(orderQuantity);
        return DeliveryPlanItem.of(demandQty).forSalesOrder(salesOrderItem.getId());
    }

    public void schedule(DeliverySchedule schedule) {
        deliveryScheduleRepository.save(schedule);
        var plan = schedule.getPlan();

        var allSchedules = deliveryScheduleRepository.findByPlanId(plan.getId());
        plan.updateScheduleProgress(allSchedules);
        deliveryPlanRepository.save(plan);

        this.pendingSchedule(plan);
    }

    public void deleteSchedule(DeliverySchedule schedule) {
        var plan = schedule.getPlan();
        deliveryScheduleRepository.delete(schedule);
        var allSchedules = deliveryScheduleRepository.findByPlanId(plan.getId());
        plan.updateScheduleProgress(allSchedules);
        deliveryPlanRepository.save(plan);

        this.pendingSchedule(plan);
    }

    public void completeSchedule(DeliveryPlan plan) {
        plan.completeSchedule();
        deliveryPlanRepository.save(plan);
    }

    public void pendingSchedule(DeliveryPlan plan) {
        plan.pendingSchedule();
        deliveryPlanRepository.save(plan);
    }

    public void completeDelivery(DeliveryPlan plan) {
        plan.completeDelivery();
        deliveryPlanRepository.save(plan);
    }

    public void pendingDelivery(DeliveryPlan plan) {
        plan.pendingDelivery();
        deliveryPlanRepository.save(plan);
    }

}

