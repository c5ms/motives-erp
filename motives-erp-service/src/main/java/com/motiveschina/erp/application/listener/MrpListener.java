package com.motiveschina.erp.application.listener;

import com.motiveschina.erp.domain.order.SalesOrderMaterialRepository;
import com.motiveschina.erp.domain.plan.material.MaterialFulfilledEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MrpListener {

    private final SalesOrderMaterialRepository salesOrderMaterialRepository;

    @EventListener
    public void on(MaterialFulfilledEvent event) {
        var fulfillment = event.getFulfillment();
        var requirement = fulfillment.getRequirement();
        var plan = requirement.getPlan();
        // what do we need to handle?


    }

}
