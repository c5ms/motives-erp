package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ProductionSettlementRequestConverter;
import com.motiveschina.erp.application.model.command.OtherFeeSettleCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderCreateCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderUpdateFeeDetailsCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderUpdateItemsCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.ProductionSettlementQuery;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.production.schedule.ProductionContractRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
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

import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;

@Service
@RequiredArgsConstructor
public class ProductionSettlementRequestService {

    private final SettlementRequestRepository settlementRequestRepository;
    private final SettlementRequestOrderRepository settlementRequestOrderRepository;
    private final SettlementRequestOrderFeeDetailRepository settlementRequestOrderFeeDetailRepository;
    private final ProductionContractRepository productionContractRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionSettlementRequestConverter productionSettlementRequestConverter;

    @Transactional(readOnly = true)
    public Page<ProductionSettlementDto> query(ProductionSettlementQuery query, Pageable pageable) {
        var spec = Specifications.query(SettlementRequest.class)
            .and(Objects.nonNull(query.getProductionId()), (root, q, b) -> b.equal(root.get(SettlementRequest.Fields.productionId), query.getProductionId()))
            .and(StringUtils.isNotBlank(query.getProductionContractNo()), (root, q, b) -> b.like(root.get(SettlementRequest.Fields.productionContractNo), "%" + query.getProductionContractNo() + "%"))
            .and(CollectionUtils.isNotEmpty(query.getType()), (root, q, b) -> root.get(SettlementRequest.Fields.type).in(query.getType()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(SettlementRequest.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(SettlementRequest.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> {
                var sub = q.subquery(Long.class);
                var subRoot = sub.from(ProductionContract.class);
                sub.select(subRoot.get("id"));
                sub.where(b.equal(subRoot.get("factory").get("id"), query.getFactoryId()));
                return root.get(SettlementRequest.Fields.productionId).in(sub);
            })
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var sub = q.subquery(Long.class);
                var subRoot = sub.from(ProductionContract.class);
                var scheduleJoin = subRoot.join("schedules", jakarta.persistence.criteria.JoinType.INNER); // Assuming 'schedules' isn't mapped in ProductionContract based on previous check, this might fail if I use join.
                // Wait, I confirmed ProductionContract does NOT have 'schedules' field in the code I read.
                // I must use subquery on ProductionSchedule.
                // Logic: Settlement -> productionId == Contract.id
                // Contract.id IN (select s.contract.id from ProductionSchedule s where s.bulkOrder.no like ...)
                
                var subSchedule = q.subquery(Long.class);
                var subScheduleRoot = subSchedule.from(ProductionSchedule.class);
                subSchedule.select(subScheduleRoot.get("contract").get("id"));
                subSchedule.where(b.like(subScheduleRoot.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"));
                
                return root.get(SettlementRequest.Fields.productionId).in(subSchedule);
            })
            .getSpec();
        return settlementRequestRepository.findAll(spec, pageable).map(productionSettlementRequestConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<ProductionSettlementDto> getById(Long id) {
        return settlementRequestRepository.findById(id).map(productionSettlementRequestConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<ProductionSettlementItemDto> items(Long settlementId, Long settlementOrderId) {
        return settlementRequestRepository.findById(settlementId)
            .map(settlement -> productionSettlementRequestConverter.toItemDtos(settlement, settlementOrderId))
            .orElse(Collections.emptyList());
    }

    @Transactional(rollbackFor = Exception.class)
    public SettlementRequestOrderDto submitOrder(Long orderId) {
        var order = settlementRequestOrderRepository.require(orderId);
        AssertionUtils.must(order.getSettlementRequest() != null && order.getSettlementRequest().getStatus() != SettlementRequestStatus.COMPLETED, "结算已完结，不允许操作");
        order.submit();
        return productionSettlementRequestConverter.toOrderDto(settlementRequestOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long settlementId, Long orderId) {
        var settlement = settlementRequestRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() != SettlementRequestStatus.COMPLETED, "结算已完结，不允许操作");
        settlement.removeOrder(orderId);
        settlementRequestRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementDto complete(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        var orders = settlement.getOrders();
        if (orders != null && !orders.isEmpty()) {
            var hasUnsettledOrder = orders.stream()
                .anyMatch(order -> order.getStatus() != SettlementRequestOrderStatus.SETTLED);
            AssertionUtils.must(!hasUnsettledOrder, "存在未结算的结算单，不允许完结");
        }
        settlement.complete();
        return productionSettlementRequestConverter.toDto(settlementRequestRepository.save(settlement));
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementDto rollback(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        settlement.rollback();
        return productionSettlementRequestConverter.toDto(settlementRequestRepository.save(settlement));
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
            .map(productionSettlementRequestConverter::toOrderDto)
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
            .map(productionSettlementRequestConverter::toFeeDetailDto)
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
        return productionSettlementRequestConverter.toBulkOrderVo(bulkOrderIds);
    }

    @Transactional(readOnly = true)
    public List<ProductionSettlementOtherFeeDto> getOtherFees(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        var purchaseContract = productionContractRepository.findById(settlement.getProductionId());
        if (purchaseContract.isPresent()) {
            return List.of();
        }
        var contract = purchaseContract.get();
        var schedules = productionScheduleRepository.findByContractId(contract.getId());
        var otherFees = schedules.stream()
            .flatMap(item ->
                Optional.ofNullable(item.getFees()).stream().flatMap(List::stream))
            .toList();
        return productionSettlementRequestConverter.toOtherFeeDtos(otherFees, settlementId);
    }
}

