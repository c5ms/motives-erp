package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.SettlementOrderCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderItemsCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderFeeDetailsCommand;
import com.motiveschina.erp.application.model.command.OtherFeeSettledCommand;
import com.motiveschina.erp.application.model.query.PurchaseSettlementQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PurchaseSettlementService {

    private final SettlementRepository settlementRepository;
    private final SettlementOrderRepository settlementOrderRepository;
    private final SettlementOrderItemRepository settlementOrderItemRepository;
    private final SettlementOrderFeeDetailRepository settlementOrderFeeDetailRepository;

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
    public void deleteOrder(Long orderId) {
        //todo 后续限制，只要没有绑定支付单或支付理论都可以删除
        var order = settlementOrderRepository.require(orderId);
        var settlement = order.getSettlement();
        if (order.getSettlement() != null && order.getSettlement().getStatus() == SettlementStatus.COMPLETED) {
            AssertionUtils.must(order.getStatus() == SettlementOrderStatus.UNSETTLED, SettlementOrder.SETTLEMENT_COMPLETED);
        }
        settlementOrderRepository.delete(order);
        if (settlement != null) {
            settlement.calculateFee();
            settlement.updateSettledQuantity();
            settlementRepository.save(settlement);
        }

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
        AssertionUtils.must(settlement.getStatus() != SettlementStatus.COMPLETED, SettlementOrder.SETTLEMENT_COMPLETED);

        var order = settlementOrderRepository.require(command.getSettlementOrderId());
        AssertionUtils.must(order.getSettlement().getId().equals(command.getSettlementId()), SettlementOrder.INVALID_STATUS);
        AssertionUtils.must(order.getStatus() == SettlementOrderStatus.UNSETTLED, SettlementOrder.INVALID_STATUS);

        var existingItems = settlementOrderItemRepository.findByOrderIds(List.of(command.getSettlementOrderId()));
        var existingItemMapById = existingItems.stream()
            .collect(java.util.stream.Collectors.toMap(
                item -> item.getId(),
                item -> item,
                (a, b) -> a
            ));
        var existingItemMapByKey = existingItems.stream()
            .collect(java.util.stream.Collectors.toMap(
                item -> item.getSettlementOrder().getId() + "_" + item.getPurchaseOrderItemId(),
                item -> item,
                (a, b) -> a
            ));

        for (var itemCommand : command.getItems()) {
            SettlementOrderItem item;

            if (itemCommand.getId() != null) {
                var existingItem = existingItemMapById.get(itemCommand.getId());
                AssertionUtils.must(existingItem != null, SettlementOrder.INVALID_STATUS);
                var finalItem = Objects.requireNonNull(existingItem);
                AssertionUtils.must(finalItem.getSettlementOrder().getId().equals(order.getId()), SettlementOrder.INVALID_STATUS);
                item = finalItem;
            } else {
                var key = order.getId() + "_" + itemCommand.getPurchaseOrderItemId();
                var existingItem = existingItemMapByKey.get(key);
                if (existingItem != null) {
                    item = existingItem;
                } else {
                    item = new SettlementOrderItem();
                    item.setSettlementOrder(order);
                }
            }

            item.setPurchaseOrderItemId(itemCommand.getPurchaseOrderItemId());
            item.setSalesOrderId(itemCommand.getSalesOrderId());
            item.setPrice(itemCommand.getPrice());
            item.setQuantity(itemCommand.getQuantity());
            item.setTotalAmount(itemCommand.getPrice().multiply(itemCommand.getQuantity()));
            item.setRemark(itemCommand.getRemark());

            settlementOrderItemRepository.save(item);
        }

        order.calculateFee();
        settlementOrderRepository.save(order);
        settlement.updateSettledQuantity();
        settlement.calculateFee();
        settlementRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateOtherFeeSettled(OtherFeeSettledCommand command) {
        var settlement = settlementRepository.require(command.getSettlementId());
        var order = settlementOrderRepository.require(command.getOrderId());
        AssertionUtils.must(order.getSettlement().getId().equals(settlement.getId()), SettlementOrder.INVALID_STATUS);
        if (command.getHasOtherFee() && settlement.getOtherFeeSettled() != null && settlement.getOtherFeeSettled()) {
            AssertionUtils.must(false, Settlement.OTHER_FEE_ALREADY_SETTLED);
        }
        order.setHasOtherFee(command.getHasOtherFee());
        settlement.setOtherFeeSettled(command.getHasOtherFee());
        order.calculateFee();
        settlementOrderRepository.save(order);
        settlement.calculateFee();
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
            .collect(java.util.stream.Collectors.toMap(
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
}

