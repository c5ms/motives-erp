package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.OtherFeeSettledCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderFeeDetailsCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderItemsCommand;
import com.motiveschina.erp.application.model.query.ProductionSettlementQuery;
import com.motiveschina.erp.domain.financial.SettlementRequest;
import com.motiveschina.erp.domain.financial.SettlementRequestItem;
import com.motiveschina.erp.domain.financial.SettlementRequestOrder;
import com.motiveschina.erp.domain.financial.SettlementRequestOrderFeeDetail;
import com.motiveschina.erp.domain.financial.SettlementRequestOrderFeeDetailRepository;
import com.motiveschina.erp.domain.financial.SettlementRequestOrderItem;
import com.motiveschina.erp.domain.financial.SettlementRequestOrderRepository;
import com.motiveschina.erp.domain.financial.SettlementRequestOrderStatus;
import com.motiveschina.erp.domain.financial.SettlementRequestRepository;
import com.motiveschina.erp.domain.financial.SettlementRequestStatus;
import com.motiveschina.erp.domain.production.contract.ProductionContractItemFee;
import com.motiveschina.erp.domain.production.contract.ProductionContractRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductionSettlementRequestService {

    private final SettlementRequestRepository settlementRequestRepository;
    private final SettlementRequestOrderRepository settlementRequestOrderRepository;
    private final SettlementRequestOrderFeeDetailRepository settlementRequestOrderFeeDetailRepository;
    private final ProductionContractRepository productionContractRepository;

    @Transactional(readOnly = true)
    public Page<SettlementRequest> query(ProductionSettlementQuery query, Pageable pageable) {
        var spec = Specifications.query(SettlementRequest.class)
            .and(Objects.nonNull(query.getProductionId()), (root, q, b) -> b.equal(root.get(SettlementRequest.Fields.productionId), query.getProductionId()))
            .and(StringUtils.isNotBlank(query.getProductionContractNo()), (root, q, b) -> b.like(root.get(SettlementRequest.Fields.productionContractNo), "%" + query.getProductionContractNo() + "%"))
            .and(CollectionUtils.isNotEmpty(query.getType()), (root, q, b) -> root.get(SettlementRequest.Fields.type).in(query.getType()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(SettlementRequest.Fields.status), query.getStatus()))
            .getSpec();
        return settlementRequestRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<SettlementRequest> items(Long settlementId) {
        return Optional.of(settlementRequestRepository.require(settlementId));
    }

    @Transactional(rollbackFor = Exception.class)
    public SettlementRequestOrder submitOrder(Long orderId) {
        var order = settlementRequestOrderRepository.require(orderId);
        AssertionUtils.must(order.getSettlementRequest() != null && order.getSettlementRequest().getStatus() != SettlementRequestStatus.COMPLETED, "结算已完结，不允许操作");
        order.submit();
        return settlementRequestOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long settlementId, Long orderId) {
        var settlement = settlementRequestRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() != SettlementRequestStatus.COMPLETED, "结算已完结，不允许操作");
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
            AssertionUtils.must(!hasUnsettledOrder, "存在未结算的结算单，不允许完结");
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
        var order = settlement.findOrder(command.getSettlementOrderId()).orElseThrow(() -> com.motiveschina.erp.framework.core.BusinessException.of("结算单不存在"));
        order.updateItems(command.getItems());
        settlementRequestRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateOtherFeeSettled(OtherFeeSettledCommand command) {
        var settlement = settlementRequestRepository.require(command.getSettlementId());
        var order = settlement.findOrder(command.getOrderId()).orElseThrow(() -> com.motiveschina.erp.framework.core.BusinessException.of("结算单不存在"));
        AssertionUtils.must(!(command.getHasOtherFee() && settlement.getOtherFeeSettled()), "其他费用已结算，不允许操作");
        settlement.setOtherFeeSettled(command.getHasOtherFee());
        order.setHasOtherFee(command.getHasOtherFee());
        order.calculateFee();
        settlementRequestRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveOrderFeeDetails(SettlementRequestOrderFeeDetailsCommand command) {
        var settlement = settlementRequestRepository.require(command.getSettlementId());
        AssertionUtils.must(settlement.getStatus() != SettlementRequestStatus.COMPLETED, "结算已完结，不允许操作");
        var order = settlement.findOrder(command.getSettlementOrderId()).orElseThrow(() -> com.motiveschina.erp.framework.core.BusinessException.of("结算需求不存在"));
        AssertionUtils.must(order.getStatus() == SettlementRequestOrderStatus.UNSETTLED, "当前状态不可操作");
        var itemMapById = order.getItems().stream()
            .collect(Collectors.toMap(
                SettlementRequestOrderItem::getId,
                Function.identity(),
                (a, b) -> a
            ));
        for (var itemCommand : command.getItems()) {
            SettlementRequestOrderFeeDetail detail;
            if (itemCommand.getId() != null) {
                detail = order.findFeeDetail(itemCommand.getId()).orElseThrow(() -> com.motiveschina.erp.framework.core.BusinessException.of("当前数据错误，不可操作"));
            } else {
                var orderItem = itemMapById.get(itemCommand.getSettlementOrderItemId());
                AssertionUtils.must(orderItem != null, "当前数据错误，不可操作");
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
        var order = settlement.findOrder(settlementOrderId).orElseThrow(() -> com.motiveschina.erp.framework.core.BusinessException.of("结算单不存在"));
        AssertionUtils.must(order.getStatus() == SettlementRequestOrderStatus.UNSETTLED, "当前状态不可操作");
        AssertionUtils.must(settlement.getStatus() != SettlementRequestStatus.COMPLETED, "结算已完结，不允许操作");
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

    @Transactional(readOnly = true)
    public List<ProductionContractItemFee> getOtherFees(Long settlementId) {
       var settlement = settlementRequestRepository.require(settlementId);
       var purchaseContract = productionContractRepository.findById(settlement.getProductionId());
        if(purchaseContract.isPresent()){
            return List.of();
        }
        return purchaseContract
            .stream()
            .flatMap(contract ->
                Optional.ofNullable(contract.getItems()).stream().flatMap(List::stream))
            .flatMap(item ->
                Optional.ofNullable(item.getFees()).stream().flatMap(List::stream))
            .toList();
    }
}

