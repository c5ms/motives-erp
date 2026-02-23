package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.DeliverySettlementRequestConverter;
import com.motiveschina.erp.application.model.command.OtherFeeSettleCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderCreateCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderUpdateItemsCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.DeliverySettlementDto;
import com.motiveschina.erp.application.model.dto.DeliverySettlementItemDto;
import com.motiveschina.erp.application.model.dto.SettlementRequestOrderDto;
import com.motiveschina.erp.application.model.query.DeliverySettlementQuery;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.production.contract.ProductionContractRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DeliverySettlementRequestService {

    private final SettlementRequestRepository settlementRequestRepository;
    private final SettlementRequestOrderRepository settlementRequestOrderRepository;
    private final SettlementRequestOrderFeeDetailRepository settlementRequestOrderFeeDetailRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final ProductionContractRepository productionContractRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final DeliverySettlementRequestConverter deliverySettlementRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;

    @Transactional(readOnly = true)
    public Page<DeliverySettlementDto> query(DeliverySettlementQuery query, Pageable pageable) {
        var spec = Specifications.query(SettlementRequest.class)
            .and(Objects.nonNull(query.getDeliveryId()), (root, q, b) -> b.equal(root.get(SettlementRequest.Fields.deliveryId), query.getDeliveryId()))
            .and(CollectionUtils.isNotEmpty(query.getType()), (root, q, b) -> root.get(SettlementRequest.Fields.type).in(query.getType()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(SettlementRequest.Fields.status), query.getStatus()))
            .getSpec();
        var page = settlementRequestRepository.findAll(spec, pageable);
        return page.map(deliverySettlementRequestConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<DeliverySettlementDto> items(Long settlementId) {
        return Optional.of(deliverySettlementRequestConverter.toDto(settlementRequestRepository.require(settlementId)));
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> shipments(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        if (settlement.getDeliveryId() == null) {
            return Collections.emptyList();
        }
        return bulkShipmentRepository.findByDeliveryBookingId(settlement.getDeliveryId()).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public SettlementRequestOrderDto submitOrder(Long orderId) {
        var order = settlementRequestOrderRepository.require(orderId);
        AssertionUtils.must(order.getSettlementRequest() != null && order.getSettlementRequest().getStatus() != SettlementRequestStatus.COMPLETED, "结算已完结，不允许操作");
        order.submit();
        return deliverySettlementRequestConverter.toOrderDto(settlementRequestOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long settlementId, Long orderId) {
        var settlement = settlementRequestRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() != SettlementRequestStatus.COMPLETED, "结算已完结，不允许操作");
        settlement.removeOrder(orderId);
        settlementRequestRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliverySettlementDto complete(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        var orders = settlement.getOrders();
        if (orders != null && !orders.isEmpty()) {
            var hasUnsettledOrder = orders.stream()
                .anyMatch(order -> order.getStatus() != SettlementRequestOrderStatus.SETTLED);
            AssertionUtils.must(!hasUnsettledOrder, "存在未结算的结算单，不允许完结");
        }
        settlement.complete();
        return deliverySettlementRequestConverter.toDto(settlementRequestRepository.save(settlement));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliverySettlementDto rollback(Long settlementId) {
        var settlement = settlementRequestRepository.require(settlementId);
        settlement.rollback();
        return deliverySettlementRequestConverter.toDto(settlementRequestRepository.save(settlement));
    }

    @Transactional(rollbackFor = Exception.class)
    public SettlementRequestOrderDto createOrder(SettlementRequestOrderCreateCommand command) {
        var settlement = settlementRequestRepository.require(command.getSettlementId());
        var items = settlement.getItems() == null ? new ArrayList<SettlementRequestItem>() : settlement.getItems();
        var order = settlement.createOrder(items);
        settlementRequestRepository.save(settlement);
        var savedOrder = settlement.getOrders()
            .stream().filter(o -> o.getNo().equals(order.getNo()))
            .findFirst()
            .get();
        return deliverySettlementRequestConverter.toOrderDto(savedOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveOrderItems(SettlementRequestOrderUpdateItemsCommand command) {
        var settlement = settlementRequestRepository.require(command.getSettlementId());
        var order = settlement.findOrder(command.getSettlementOrderId()).orElseThrow(() -> com.motiveschina.erp.framework.core.BusinessException.of("结算单不存在"));
        //初始化一个费用项单位
        command.getItems().forEach(item -> item.setQuantity(BigDecimal.ONE));
        order.updateItems(command.getItems());
        settlementRequestRepository.save(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateOtherFeeSettled(OtherFeeSettleCommand command) {
        var settlement = settlementRequestRepository.require(command.getSettlementId());
        var order = settlement.findOrder(command.getOrderId()).orElseThrow(() -> com.motiveschina.erp.framework.core.BusinessException.of("结算单不存在"));
        AssertionUtils.must(!(command.getHasOtherFee() && Boolean.TRUE.equals(settlement.getOtherFeeSettled())), "其他费用已结算，不允许操作");
        settlement.setOtherFeeSettled(command.getHasOtherFee());
        order.setHasOtherFee(command.getHasOtherFee());
        order.calculateFee();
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

    public List<DeliverySettlementItemDto> toItemDtos(DeliverySettlementDto settlement, Long settlementOrderId) {
        return deliverySettlementRequestConverter.toItemDtos(settlementRequestRepository.require(settlement.getId()), settlementOrderId);
    }

    public List<BulkOrderVo> toBulkOrderVo(List<Long> bulkOrderIds) {
        return deliverySettlementRequestConverter.toBulkOrderVo(bulkOrderIds);
    }
}
