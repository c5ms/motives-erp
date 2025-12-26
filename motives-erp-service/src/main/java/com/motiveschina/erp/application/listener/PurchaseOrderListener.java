package com.motiveschina.erp.application.listener;

import com.motiveschina.erp.domain.purchasev2.event.PurchaseContractRevokedEvent;
import com.motiveschina.erp.domain.purchasev2.event.PurchaseContractSubmittedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseOrderListener {

    @EventListener
    @Transactional
    public void on(PurchaseContractSubmittedEvent event) {
        // 合同提交之后，根据合同计算供应商物料的最新采购价格

    }

    @EventListener
    @Transactional
    public void on(PurchaseContractRevokedEvent event) {
        // 根据采购合同，删除供应商物料的相关采购记录

    }

}
