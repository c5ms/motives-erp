package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.SettlementOrderCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderItemsCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderFeeDetailsCommand;
import com.motiveschina.erp.application.model.command.OtherFeeSettledCommand;
import com.motiveschina.erp.application.model.query.PurchaseSettlementQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOtherFee;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOtherFeeRepository;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseSettlementService {

    private final SettlementRepository settlementRepository;
    private final SettlementOrderRepository settlementOrderRepository;
    private final SettlementOrderFeeDetailRepository settlementOrderFeeDetailRepository;
    private final MaterialPurchaseOtherFeeRepository materialPurchaseOtherFeeRepository;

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


    @Transactional(rollbackFor = Exception.class)
    public SettlementOrder submitOrder(Long orderId) {
        var order = settlementOrderRepository.require(orderId);
        AssertionUtils.must(order.getSettlement() != null && order.getSettlement().getStatus() != SettlementStatus.COMPLETED, SettlementOrder.SETTLEMENT_COMPLETED);
        order.submit();
        return settlementOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long settlementId, Long orderId) {
        //todo 后续限制，只要没有绑定支付单或支付理论都可以删除
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() != SettlementStatus.COMPLETED, SettlementOrder.SETTLEMENT_COMPLETED);

        settlement.removeOrder(orderId);
        settlementRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public Settlement complete(Long settlementId) {
        var settlement = settlementRepository.require(settlementId);
        var orders = settlement.getOrders();
        if (orders != null && !orders.isEmpty()) {
            var hasUnsettledOrder = orders.stream()
                .anyMatch(order -> order.getStatus() != SettlementOrderStatus.SETTLED);
            AssertionUtils.must(!hasUnsettledOrder, Settlement.SETTLEMENT_ORDER_UNSETTLED);
        }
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
    public SettlementOrder createOrder(SettlementOrderCommand command) {
        var settlement = settlementRepository.require(command.getSettlementId());
        AssertionUtils.must(settlement.getStatus() != SettlementStatus.COMPLETED, SettlementOrder.SETTLEMENT_COMPLETED);

        var order = new SettlementOrder();
        order.setNo(ServiceUtils.nextNo(NoType.SETTLEMENT_ORDER));
        order.setSettlement(settlement);
        order.setType(settlement.getType());
        var fee = order.getFee();
        fee.setTotalAmount(BigDecimal.ZERO);
        fee.setAmount(BigDecimal.ZERO);
        fee.setOtherAmount(BigDecimal.ZERO);
        fee.setDeductionAmount(BigDecimal.ZERO);
        fee.setAdditionAmount(BigDecimal.ZERO);
        order.setCurrency(settlement.getCurrency());
        order.setPaymentMethod(settlement.getPaymentMethod());
        order.setStatus(SettlementOrderStatus.UNSETTLED);

        return settlementOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveOrderItems(SettlementOrderItemsCommand command) {
        var settlement = settlementRepository.require(command.getSettlementId());
        var order = settlement.findOrder(command.getSettlementOrderId()).orElseThrow(Settlement.SETTLEMENT_ORDER_NOT_EXIST::toException);
        order.updateItems(command.getItems());
        settlementRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateOtherFeeSettled(OtherFeeSettledCommand command) {
        var settlement = settlementRepository.require(command.getSettlementId());
        var order = settlement.findOrder(command.getOrderId()).orElseThrow(Settlement.SETTLEMENT_ORDER_NOT_EXIST::toException);
        //如果当前订单勾选其他费用,但已经被选择结算情况判断
        AssertionUtils.must(!(command.getHasOtherFee() && settlement.getOtherFeeSettled()), Settlement.OTHER_FEE_ALREADY_SETTLED);
        settlement.setOtherFeeSettled(command.getHasOtherFee());
        order.setHasOtherFee(command.getHasOtherFee());
        order.calculateFee();
        settlementRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveOrderFeeDetails(SettlementOrderFeeDetailsCommand command) {
        var settlement = settlementRepository.require(command.getSettlementId());
        AssertionUtils.must(settlement.getStatus() != SettlementStatus.COMPLETED, SettlementOrder.SETTLEMENT_COMPLETED);

        var order = settlementOrderRepository.require(command.getSettlementOrderId());
        AssertionUtils.must(order.getSettlement().getId().equals(command.getSettlementId()), SettlementOrder.INVALID_STATUS);
        AssertionUtils.must(order.getStatus() == SettlementOrderStatus.UNSETTLED, SettlementOrder.INVALID_STATUS);

        var existingItems = settlementOrderFeeDetailRepository.findByOrderId(command.getSettlementOrderId());
        var existingItemMapById = existingItems.stream()
            .collect(Collectors.toMap(
                item -> item.getId(),
                item -> item,
                (a, b) -> a
            ));

        for (var itemCommand : command.getItems()) {
            SettlementOrderFeeDetail item;

            if (itemCommand.getId() != null) {
                var existingItem = existingItemMapById.get(itemCommand.getId());
                AssertionUtils.must(existingItem != null, SettlementOrder.INVALID_STATUS);
                var finalItem = Objects.requireNonNull(existingItem);
                AssertionUtils.must(finalItem.getSettlementOrder().getId().equals(order.getId()), SettlementOrder.INVALID_STATUS);
                item = finalItem;
            } else {
                item = new SettlementOrderFeeDetail();
                item.setSettlementOrder(order);
            }

            item.setSalesOrderId(itemCommand.getSalesOrderId());
            item.setName(itemCommand.getName());
            item.setType(itemCommand.getType());
            item.setFee(itemCommand.getFee());
            item.setRemark(itemCommand.getRemark());

            settlementOrderFeeDetailRepository.save(item);
        }

        order.calculateFee();
        settlementOrderRepository.save(order);
        settlement.calculateFee();
        settlementRepository.save(settlement);
    }

    @Transactional(readOnly = true)
    public List<SettlementOrderFeeDetail> feeDetails(Long settlementOrderId) {
        return settlementOrderFeeDetailRepository.findByOrderId(settlementOrderId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOrderFeeDetails(Long settlementOrderId, List<Long> detailIds) {
        var order = settlementOrderRepository.require(settlementOrderId);
        AssertionUtils.must(order.getStatus() == SettlementOrderStatus.UNSETTLED, SettlementOrder.INVALID_STATUS);
        var settlement = order.getSettlement();
        AssertionUtils.must(settlement != null && settlement.getStatus() != SettlementStatus.COMPLETED, SettlementOrder.SETTLEMENT_COMPLETED);
        order.removeFeeDetails(detailIds);
        settlementOrderRepository.save(order);
        Objects.requireNonNull(settlement).calculateFee();
        settlementRepository.save(settlement);
    }

    @Transactional(readOnly = true)
    public List<Long> getSettlementSalesOrderIds(Long settlementId) {
        var settlement = settlementRepository.require(settlementId);
        return settlement.getItems().stream()
            .map(SettlementItem::getSalesOrderId)
            .distinct()
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseOtherFee> getOtherFees(Long settlementId) {
        var settlement = settlementRepository.require(settlementId);
        //todo 这块是有问题的，需要等平哥改完在调整
        return materialPurchaseOtherFeeRepository.findByOrderId(settlement.getPurchaseOrderId());
    }
}

