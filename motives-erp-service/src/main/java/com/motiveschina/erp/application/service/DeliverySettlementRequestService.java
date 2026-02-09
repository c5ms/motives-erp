package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.OtherFeeSettledCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderFeeDetailsCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderItemsCommand;
import com.motiveschina.erp.application.model.query.DeliverySettlementQuery;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.production.contract.ProductionContractItemFee;
import com.motiveschina.erp.domain.production.contract.ProductionContractRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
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
public class DeliverySettlementRequestService {

    private final SettlementRequestRepository settlementRequestRepository;
    private final SettlementRequestOrderRepository settlementRequestOrderRepository;
    private final SettlementRequestOrderFeeDetailRepository settlementRequestOrderFeeDetailRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final ProductionContractRepository productionContractRepository;
    private final ProductionScheduleRepository productionScheduleRepository;

    @Transactional(readOnly = true)
    public Page<SettlementRequest> query(DeliverySettlementQuery query, Pageable pageable) {
        var filter = SettlementRequestFilter.builder()
            .deliveryId(query.getDeliveryId())
            .type(query.getType())
            .status(query.getStatus())
            .build();
        return settlementRequestRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<SettlementRequest> items(Long settlementId) {
        return Optional.of(settlementRequestRepository.require(settlementId));
    }

    @Transactional(rollbackFor = Exception.class)
    public SettlementRequestOrder submitOrder(Long orderId) {
        var order = settlementRequestOrderRepository.require(orderId);
        AssertionUtils.must(order.getSettlementRequest() != null && order.getSettlementRequest().getStatus() != SettlementRequestStatus.COMPLETED, SettlementRequestOrder.SETTLEMENT_COMPLETED);
        order.submit();
        return settlementRequestOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long settlementId, Long orderId) {
        var settlement = settlementRequestRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() != SettlementRequestStatus.COMPLETED, SettlementRequestOrder.SETTLEMENT_COMPLETED);
        settlement.removeOrder(orderId);
        settlementRequestRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public SettlementRequest complete(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        var orders = settlement.getOrders();
        if (orders != null && !orders.isEmpty()) {
            var hasUnsettledOrder = orders.stream()
                .anyMatch(order -> order.getStatus() != SettlementRequestOrderStatus.SETTLED);
            AssertionUtils.must(!hasUnsettledOrder, SettlementRequest.SETTLEMENT_ORDER_UNSETTLED);
        }
        settlement.complete();
        return settlementRequestRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public SettlementRequest rollback(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        settlement.rollback();
        return settlementRequestRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public SettlementRequestOrder createOrder(SettlementRequestOrderCommand command) {
        var settlement = settlementRequestRepository.require(command.getSettlementId());
        var items = settlement.getItems() == null ? new ArrayList<SettlementRequestItem>() : settlement.getItems();
        var order = settlement.createOrder(items);
        settlementRequestRepository.save(settlement);
        return settlement.getOrders()
            .stream().filter(o -> o.getNo().equals(order.getNo()))
            .findFirst()
            .get();
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveOrderItems(SettlementRequestOrderItemsCommand command) {
        var settlement = settlementRequestRepository.require(command.getSettlementId());
        var order = settlement.findOrder(command.getSettlementOrderId()).orElseThrow(SettlementRequest.SETTLEMENT_ORDER_NOT_EXIST::toException);
        order.updateItems(command.getItems());
        settlementRequestRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateOtherFeeSettled(OtherFeeSettledCommand command) {
        var settlement = settlementRequestRepository.require(command.getSettlementId());
        var order = settlement.findOrder(command.getOrderId()).orElseThrow(SettlementRequest.SETTLEMENT_ORDER_NOT_EXIST::toException);
        AssertionUtils.must(!(command.getHasOtherFee() && Boolean.TRUE.equals(settlement.getOtherFeeSettled())), SettlementRequest.OTHER_FEE_ALREADY_SETTLED);
        settlement.setOtherFeeSettled(command.getHasOtherFee());
        order.setHasOtherFee(command.getHasOtherFee());
        order.calculateFee();
        settlementRequestRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveOrderFeeDetails(SettlementRequestOrderFeeDetailsCommand command) {
        var settlement = settlementRequestRepository.require(command.getSettlementId());
        AssertionUtils.must(settlement.getStatus() != SettlementRequestStatus.COMPLETED, SettlementRequestOrder.SETTLEMENT_COMPLETED);
        var order = settlement.findOrder(command.getSettlementOrderId()).orElseThrow(SettlementRequest.SETTLEMENT_NOT_EXIST::toException);
        AssertionUtils.must(order.getStatus() == SettlementRequestOrderStatus.UNSETTLED, SettlementRequestOrder.INVALID_STATUS);
        var itemMapById = order.getItems().stream()
            .collect(Collectors.toMap(
                SettlementRequestOrderItem::getId,
                Function.identity(),
                (a, b) -> a
            ));
        for (var itemCommand : command.getItems()) {
            SettlementRequestOrderFeeDetail detail;
            if (itemCommand.getId() != null) {
                detail = order.findFeeDetail(itemCommand.getId()).orElseThrow(SettlementRequestOrder.INVALID_DATA::toException);
            } else {
                var orderItem = itemMapById.get(itemCommand.getSettlementOrderItemId());
                AssertionUtils.must(orderItem != null, SettlementRequestOrder.INVALID_DATA);
                detail = new SettlementRequestOrderFeeDetail();
                detail.setSettlementRequestOrderItem(orderItem);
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
        settlementRequestRepository.save(settlement);
    }

    @Transactional(readOnly = true)
    public List<SettlementRequestOrderFeeDetail> feeDetails(Long settlementOrderId) {
        return settlementRequestOrderFeeDetailRepository.findBySettlementOrderId(settlementOrderId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOrderFeeDetails(Long settlementId, Long settlementOrderId, List<Long> detailIds) {
        var settlement = settlementRequestRepository.require(settlementId);
        var order = settlement.findOrder(settlementOrderId).orElseThrow(SettlementRequest.SETTLEMENT_ORDER_NOT_EXIST::toException);
        AssertionUtils.must(order.getStatus() == SettlementRequestOrderStatus.UNSETTLED, SettlementRequestOrder.INVALID_STATUS);
        AssertionUtils.must(settlement.getStatus() != SettlementRequestStatus.COMPLETED, SettlementRequestOrder.SETTLEMENT_COMPLETED);
        order.removeFeeDetails(detailIds);
        settlementRequestRepository.save(settlement);
    }

    @Transactional(readOnly = true)
    public List<Long> getSettlementBulkOrderIds(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        return settlement.getItems().stream()
            .map(SettlementRequestItem::getBulkOrderId)
            .distinct()
            .toList();
    }

    /**
     * 查询其他费用明细列表。暂时调用生产结算模块的其他费用查询逻辑，后续调整。
     * 通过出运单关联的排产找到加工合同，获取加工合同的其他费用。
     */
    @Transactional(readOnly = true)
    public List<ProductionContractItemFee> getOtherFees(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        return productionContractRepository.findById(settlement.getProductionId())
            .stream()
            .flatMap(contract ->
                Optional.ofNullable(contract.getItems()).stream().flatMap(List::stream))
            .flatMap(item ->
                Optional.ofNullable(item.getFees()).stream().flatMap(List::stream))
            .toList();
    }
}
