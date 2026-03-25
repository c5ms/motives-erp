package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.PurchaseSettlementRequestConverter;
import com.motiveschina.erp.application.model.command.OtherFeeSettleCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderCreateCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderUpdateFeeDetailsCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderUpdateItemsCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.PurchaseSettlementQuery;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseSettlementRequestService {

    private final SettlementRequestRepository settlementRequestRepository;
    private final SettlementRequestItemRepository settlementRequestItemRepository;
    private final SettlementRequestOrderRepository settlementRequestOrderRepository;
    private final SettlementRequestOrderFeeDetailRepository settlementRequestOrderFeeDetailRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final PurchaseSettlementRequestConverter purchaseSettlementRequestConverter;

    @Transactional(readOnly = true)
    public Page<PurchaseSettlementDto> query(PurchaseSettlementQuery query, Pageable pageable) {
        var spec = Specifications.query(SettlementRequest.class)
            .and(Objects.nonNull(query.getPurchaseId()), (root, q, b) -> b.equal(root.get(SettlementRequest.Fields.purchaseId), query.getPurchaseId()))
            .and(StringUtils.isNotBlank(query.getPurchaseContractNo()), (root, q, b) -> b.like(root.get(SettlementRequest.Fields.purchaseContractNo), "%" + query.getPurchaseContractNo() + "%"))
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> {
                var sq = q.subquery(Long.class);
                var contractRoot = sq.from(MaterialPurchaseContract.class);
                sq.select(contractRoot.get("id"))
                    .where(b.equal(contractRoot.get(MaterialPurchaseContract.Fields.supplier).get("id"), query.getSupplierId()));
                return root.get(SettlementRequest.Fields.purchaseId).in(sq);
            })
            .and(CollectionUtils.isNotEmpty(query.getType()), (root, q, b) -> root.get(SettlementRequest.Fields.type).in(query.getType()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(SettlementRequest.Fields.status), query.getStatus()))
            .getSpec();
        return settlementRequestRepository.findAll(spec, pageable).map(purchaseSettlementRequestConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<PurchaseSettlementDto> getById(Long id) {
        return settlementRequestRepository.findById(id).map(purchaseSettlementRequestConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<PurchaseSettlementItemDto> items(Long settlementId, Long settlementOrderId) {
        return settlementRequestRepository.findById(settlementId)
            .map(settlement -> purchaseSettlementRequestConverter.toItemDtos(settlement, settlementOrderId))
            .orElse(Collections.emptyList());
    }

    @Transactional(readOnly = true)
    public List<PurchaseSettlementItemDto> itemsBySettlementItemIds(List<Long> settlementItemIds) {
        if (CollectionUtils.isEmpty(settlementItemIds)) {
            return Collections.emptyList();
        }
        var distinct = settlementItemIds.stream().distinct().toList();
        var entities = settlementRequestItemRepository.findAllById(distinct);
        AssertionUtils.must(entities.size() == distinct.size(), "存在无效的结算项");
        var byId = entities.stream().collect(Collectors.toMap(SettlementRequestItem::getId, Function.identity()));
        return distinct.stream()
            .map(byId::get)
            .filter(Objects::nonNull)
            .map(item -> purchaseSettlementRequestConverter.toItemDto(item.getSettlementRequest(), item, null))
            .toList();
    }


    @Transactional(rollbackFor = Exception.class)
    public SettlementRequestOrderDto submitOrder(Long orderId) {
        var order = settlementRequestOrderRepository.require(orderId);
        AssertionUtils.must(order.getSettlementRequest() != null && order.getSettlementRequest().getStatus() != SettlementRequestStatus.COMPLETED, "结算已完结，不允许操作");
        order.submit();
        return purchaseSettlementRequestConverter.toOrderDto(settlementRequestOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long settlementId, Long orderId) {
        //todo 后续限制，只要没有绑定支付单或支付理论都可以删除
        var settlement = settlementRequestRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() != SettlementRequestStatus.COMPLETED, "结算已完结，不允许操作");

        settlement.removeOrder(orderId);
        settlementRequestRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto complete(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        var orders = settlement.getOrders();
        if (orders != null && !orders.isEmpty()) {
            var hasUnsettledOrder = orders.stream()
                .anyMatch(order -> order.getStatus() != SettlementRequestOrderStatus.SETTLED);
            AssertionUtils.must(!hasUnsettledOrder, "存在未结算的结算单，不允许完结");
        }
        settlement.complete();
        return purchaseSettlementRequestConverter.toDto(settlementRequestRepository.save(settlement));
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto rollback(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        settlement.rollback();
        return purchaseSettlementRequestConverter.toDto(settlementRequestRepository.save(settlement));
    }

    @Transactional(rollbackFor = Exception.class)
    public SettlementRequestOrderDto createOrder(SettlementRequestOrderCreateCommand command) {
        var settlement = settlementRequestRepository.require(command.getSettlementId());
        var items = settlement.getItems() == null ? new ArrayList<SettlementRequestItem>() : settlement.getItems();
        var order = settlement.createOrder(items);
        settlementRequestRepository.save(settlement);
        return settlement.getOrders()
            .stream().filter(o -> o.getNo().equals(order.getNo()))
            .findFirst()
            .map(purchaseSettlementRequestConverter::toOrderDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveOrderItems(SettlementRequestOrderUpdateItemsCommand command) {
        var settlement = settlementRequestRepository.require(command.getSettlementId());
        var order = settlement.findOrder(command.getSettlementOrderId()).orElseThrow(() -> com.motiveschina.erp.framework.core.BusinessException.of("结算单不存在"));
        order.updateItems(command.getItems());
        settlementRequestRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateOtherFeeSettled(OtherFeeSettleCommand command) {
        var settlement = settlementRequestRepository.require(command.getSettlementId());
        var order = settlement.findOrder(command.getOrderId()).orElseThrow(() -> com.motiveschina.erp.framework.core.BusinessException.of("结算单不存在"));
        //如果当前订单勾选其他费用,但已经被选择结算情况判断
        AssertionUtils.must(!(command.getHasOtherFee() && settlement.getOtherFeeSettled()), "其他费用已结算，不允许操作");
        settlement.setOtherFeeSettled(command.getHasOtherFee());
        order.setHasOtherFee(command.getHasOtherFee());
        order.calculateFee();
        settlementRequestRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveOrderFeeDetails(SettlementRequestOrderUpdateFeeDetailsCommand command) {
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
    public List<SettlementRequestOrderFeeDetailDto> feeDetails(Long settlementOrderId) {
        return settlementRequestOrderFeeDetailRepository.findBySettlementOrderId(settlementOrderId).stream()
            .map(purchaseSettlementRequestConverter::toFeeDetailDto)
            .toList();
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
    public List<BulkOrderVo> getSettlementBulkOrderIds(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        var bulkOrderIds = settlement.getItems().stream()
            .map(SettlementRequestItem::getBulkOrderId)
            .distinct()
            .toList();
        return purchaseSettlementRequestConverter.toBulkOrderVo(bulkOrderIds);
    }

    @Transactional(readOnly = true)
    public List<PurchaseSettlementOtherFeeDto> getOtherFees(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        var materialPurchaseContract = materialPurchaseContractRepository.findById(settlement.getPurchaseId());
        if (materialPurchaseContract.isEmpty()) {
            return List.of();
        }
        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(settlement.getPurchaseId());
        var otherFees = purchaseSchedules.stream()
            .flatMap(purchaseSchedule ->
                Optional.ofNullable(purchaseSchedule.getPurchaseFees()).stream().flatMap(List::stream))
            .toList();
        return purchaseSettlementRequestConverter.toOtherFeeDtos(otherFees, settlementId);
    }
}

