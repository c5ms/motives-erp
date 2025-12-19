package com.motiveschina.erp.application.listener;

import com.motiveschina.erp.application.service.support.ProductionPlanManager;
import com.motiveschina.erp.domain.order.SalesOrderPlanRepository;
import com.motiveschina.erp.domain.order.SalesOrderRepository;
import com.motiveschina.erp.domain.order.SalesOrderScheduleStatus;
import com.motiveschina.erp.domain.order.event.SalesOrderItemChangeEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SalesOrderListener {

    private final SalesOrderPlanRepository salesOrderPlanRepository;
    private final ProductionPlanManager productionPlanManager;

    @EventListener
    public void on(SalesOrderItemChangeEvent event) {
        var salesOrder = event.getSalesOrder();

        if (salesOrder.isNew()) {
            return;
        }

        var planId = event.getSalesOrder().getPlanId();
        if (null != planId) {
            log.info("订单已有执行计划，订单明细变更后自动重新申请物料计算：{}", salesOrder.getId());
            var plan = salesOrderPlanRepository.require(planId);
            plan.pendingMaterialPlan();
            salesOrderPlanRepository.save(plan);
        }

        if (salesOrder.getScheduleStatus() != SalesOrderScheduleStatus.PENDING) {
            log.info("订单已申请排产，订单明细变更后自动重新申请排产：{}", salesOrder.getId());
            productionPlanManager.planFor(salesOrder);
        }
    }

}
