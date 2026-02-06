package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.OtherFeeSettledCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderFeeDetailsCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderItemsCommand;
import com.motiveschina.erp.application.model.query.ShippingSettlementQuery;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentFilter;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.production.contract.ProductionContractItemFee;
import com.motiveschina.erp.domain.production.contract.ProductionContractRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShippingSettlementService {

    private final SettlementRepository settlementRepository;
    private final SettlementOrderRepository settlementOrderRepository;
    private final SettlementOrderFeeDetailRepository settlementOrderFeeDetailRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final ProductionContractRepository productionContractRepository;
    private final ProductionScheduleRepository productionScheduleRepository;

    @Transactional(readOnly = true)
    public Page<Settlement> query(ShippingSettlementQuery query, Pageable pageable) {
        var filter = SettlementFilter.builder()
            .deliveryId(query.getDeliveryId())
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
        var items = settlement.getItems() == null ? new ArrayList<SettlementItem>() : settlement.getItems();
        var order = settlement.createOrder(items);
        settlementRepository.save(settlement);
        return settlement.getOrders()
            .stream().filter(o -> o.getNo().equals(order.getNo()))
            .findFirst()
            .get();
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
        AssertionUtils.must(!(command.getHasOtherFee() && Boolean.TRUE.equals(settlement.getOtherFeeSettled())), Settlement.OTHER_FEE_ALREADY_SETTLED);
        settlement.setOtherFeeSettled(command.getHasOtherFee());
        order.setHasOtherFee(command.getHasOtherFee());
        order.calculateFee();
        settlementRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveOrderFeeDetails(SettlementOrderFeeDetailsCommand command) {
        var settlement = settlementRepository.require(command.getSettlementId());
        AssertionUtils.must(settlement.getStatus() != SettlementStatus.COMPLETED, SettlementOrder.SETTLEMENT_COMPLETED);
        var order = settlement.findOrder(command.getSettlementOrderId()).orElseThrow(Settlement.SETTLEMENT_NOT_EXIST::toException);
        AssertionUtils.must(order.getStatus() == SettlementOrderStatus.UNSETTLED, SettlementOrder.INVALID_STATUS);
        var itemMapById = order.getItems().stream()
            .collect(Collectors.toMap(
                SettlementOrderItem::getId,
                Function.identity(),
                (a, b) -> a
            ));
        for (var itemCommand : command.getItems()) {
            SettlementOrderFeeDetail detail;
            if (itemCommand.getId() != null) {
                detail = order.findFeeDetail(itemCommand.getId()).orElseThrow(SettlementOrder.INVALID_DATA::toException);
            } else {
                var orderItem = itemMapById.get(itemCommand.getSettlementOrderItemId());
                AssertionUtils.must(orderItem != null, SettlementOrder.INVALID_DATA);
                detail = new SettlementOrderFeeDetail();
                detail.setSettlementOrderItem(orderItem);
                detail.setSettlementOrderId(order.getId());
                orderItem.getFeeDetails().add(detail);
            }
            detail.setBulkOrderId(itemCommand.getBulkOrderId());
            detail.setName(itemCommand.getName());
            detail.setType(itemCommand.getType());
            detail.setFee(itemCommand.getFee());
            detail.setRemark(itemCommand.getRemark());
        }
        order.calculateFee();
        settlementRepository.save(settlement);
    }

    @Transactional(readOnly = true)
    public List<SettlementOrderFeeDetail> feeDetails(Long settlementOrderId) {
        return settlementOrderFeeDetailRepository.findBySettlementOrderId(settlementOrderId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOrderFeeDetails(Long settlementId, Long settlementOrderId, List<Long> detailIds) {
        var settlement = settlementRepository.require(settlementId);
        var order = settlement.findOrder(settlementOrderId).orElseThrow(Settlement.SETTLEMENT_ORDER_NOT_EXIST::toException);
        AssertionUtils.must(order.getStatus() == SettlementOrderStatus.UNSETTLED, SettlementOrder.INVALID_STATUS);
        AssertionUtils.must(settlement.getStatus() != SettlementStatus.COMPLETED, SettlementOrder.SETTLEMENT_COMPLETED);
        order.removeFeeDetails(detailIds);
        settlementRepository.save(settlement);
    }

    @Transactional(readOnly = true)
    public List<Long> getSettlementBulkOrderIds(Long settlementId) {
        var settlement = settlementRepository.require(settlementId);
        return settlement.getItems().stream()
            .map(SettlementItem::getBulkOrderId)
            .distinct()
            .toList();
    }

    /**
     * 查询其他费用明细列表。暂时调用生产结算模块的其他费用查询逻辑，后续调整。
     * 通过出运单关联的排产找到加工合同，获取加工合同的其他费用。
     */
    @Transactional(readOnly = true)
    public List<ProductionContractItemFee> getOtherFees(Long settlementId) {
        var settlement = settlementRepository.require(settlementId);
        return productionContractRepository.findById(settlement.getProductionId())
            .stream()
            .flatMap(contract ->
                Optional.ofNullable(contract.getItems()).stream().flatMap(List::stream))
            .flatMap(item ->
                Optional.ofNullable(item.getFees()).stream().flatMap(List::stream))
            .toList();
    }
}
