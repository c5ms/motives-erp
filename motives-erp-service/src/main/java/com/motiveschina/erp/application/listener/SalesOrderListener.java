package com.motiveschina.erp.application.listener;

import com.motiveschina.erp.domain.order.SalesOrderPlanRepository;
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

    @EventListener
    public void on(SalesOrderItemChangeEvent event) {
        log.info("监听到订单项变更事件,将标记对应的跟单计划需要刷新物料需求：{}", event.getSalesOrder().getId());
        var planId = event.getSalesOrder().getPlanId();
        if (null != planId) {
            salesOrderPlanRepository.findById(planId).ifPresent(plan -> {
                plan.pendingMaterialPlan();
                plan.pendingProductionPlan();
                salesOrderPlanRepository.save(plan);
            });
        }
    }

}
