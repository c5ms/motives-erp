package com.motiveschina.erp.application.listener;

import com.motiveschina.erp.application.service.SalesOrderExecutionService;
import com.motiveschina.erp.domain.order.event.SalesOrderItemChangeEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SalesOrderListener {

    private final SalesOrderExecutionService salesOrderExecutionService;

    @EventListener
    public void on(SalesOrderItemChangeEvent event) {
        log.info("监听到订单项变更事件,将标记对应的跟单计划需要刷新物料需求：{}", event.getSalesOrder().getId());
        var executionId = event.getSalesOrder().getExecutionId();
        if (null != executionId) {
            salesOrderExecutionService.dirty(executionId);
        }
    }

}
