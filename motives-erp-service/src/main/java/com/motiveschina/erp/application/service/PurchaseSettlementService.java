package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.CreateSettlementOrderCommand;
import com.motiveschina.erp.application.model.command.PurchaseSettlementItemAdjustCommand;
import com.motiveschina.erp.application.model.query.PurchaseSettlementQuery;
import com.motiveschina.erp.domain.financial.Settlement;
import com.motiveschina.erp.domain.financial.SettlementFilter;
import com.motiveschina.erp.domain.financial.SettlementOrder;
import com.motiveschina.erp.domain.financial.SettlementOrderRepository;
import com.motiveschina.erp.domain.financial.SettlementOrderStatus;
import com.motiveschina.erp.domain.financial.SettlementRepository;
import com.motiveschina.erp.domain.financial.SettlementStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PurchaseSettlementService {

    private final SettlementRepository settlementRepository;
    private final SettlementOrderRepository settlementOrderRepository;

    @Transactional(readOnly = true)
    public Page<Settlement> query(PurchaseSettlementQuery query, Pageable pageable) {
        var filter = SettlementFilter.builder()
            .purchaseOrderNo(query.getPurchaseOrderNo())
            .purchaseContractNo(query.getPurchaseContractNo())
            .type(query.getType())
            .status(query.getStatus())
            .build();
        return settlementRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Settlement> items(Long settlementId) {
        return Optional.of(settlementRepository.require(settlementId));
    }

    @Transactional
    public void adjustItems(Long settlementId, List<PurchaseSettlementItemAdjustCommand> commands) {
        if (settlementId == null || commands == null || commands.isEmpty()) {
            return;
        }
        // 目前仅接受前端传入的数据，不做具体业务处理
    }

    @Transactional(rollbackFor = Exception.class)
    public SettlementOrder submitOrder(Long orderId) {
        var order = settlementOrderRepository.require(orderId);
        AssertionUtils.must(order.getSettlement() != null && order.getSettlement().getStatus() != SettlementStatus.COMPLETED, SettlementOrder.SETTLEMENT_COMPLETED);
        order.submit();
        return settlementOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long orderId) {
        var order = settlementOrderRepository.require(orderId);
        if (order.getSettlement() != null && order.getSettlement().getStatus() == SettlementStatus.COMPLETED) {
            AssertionUtils.must(order.getStatus() == SettlementOrderStatus.DRAFT, SettlementOrder.SETTLEMENT_COMPLETED);
        }
        //todo 后续限制，只要没有绑定支付单或支付理论都可以删除，删除时需要重新计算订单的费用和已结算数量，同时order的item也需要删除
        settlementOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public Settlement complete(Long settlementId) {
        //todo 如果有其他费用结算未结算，不让关闭
        var settlement = settlementRepository.require(settlementId);
        settlement.complete();
        return settlementRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public Settlement rollback(Long settlementId) {
        var settlement = settlementRepository.require(settlementId);
        settlement.rollback();
        return settlementRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public SettlementOrder createOrder(CreateSettlementOrderCommand command) {
        var settlement = settlementRepository.require(command.getSettlementId());
        AssertionUtils.must(settlement.getStatus() != SettlementStatus.COMPLETED, SettlementOrder.SETTLEMENT_COMPLETED);
        
        var order = new SettlementOrder();
        order.setSettlement(settlement);
        order.setType(settlement.getType());
        order.setAmount(ObjectUtils.defaultIfNull(command.getAmount(), BigDecimal.ZERO));
        order.setCurrency(ObjectUtils.defaultIfNull(command.getCurrency(), settlement.getCurrency()));
        order.setPaymentMethod(ObjectUtils.defaultIfNull(command.getPaymentMethod(), settlement.getPaymentMethod()));
        order.setRemark(command.getRemark());
        order.setStatus(SettlementOrderStatus.DRAFT);
        
        return settlementOrderRepository.save(order);
    }
}

