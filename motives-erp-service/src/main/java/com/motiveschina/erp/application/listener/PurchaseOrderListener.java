package com.motiveschina.erp.application.listener;

import com.motiveschina.erp.application.service.support.ProductionPlanManager;
import com.motiveschina.erp.domain.order.SalesOrderPlanRepository;
import com.motiveschina.erp.domain.order.SalesOrderScheduleStatus;
import com.motiveschina.erp.domain.order.event.SalesOrderItemChangeEvent;
import com.motiveschina.erp.domain.purchase.event.MaterialPurchaseContractSubmittedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseOrderListener {

    private final SalesOrderPlanRepository salesOrderPlanRepository;
    private final ProductionPlanManager productionPlanManager;

    @EventListener
    public void on(MaterialPurchaseContractSubmittedEvent event) {
        event.getPurchaseOrder().getItems()
            .stream().flatMap(item -> item.getDetails().stream())
        // TODO 根据采购明细的供应商物料分组，找到其中物料最大的价格，然后设置供应商物料的最新采购价格为它
        ;
    }

}
