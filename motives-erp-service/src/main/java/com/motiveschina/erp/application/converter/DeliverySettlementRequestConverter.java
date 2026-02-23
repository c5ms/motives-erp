package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliverySettlementDto;
import com.motiveschina.erp.application.model.dto.DeliverySettlementItemDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementOtherFeeDto;
import com.motiveschina.erp.application.model.dto.SettlementRequestOrderDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFeeRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.production.contract.ProductionContractItemFee;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Component
@RequiredArgsConstructor

public class DeliverySettlementRequestConverter {

    private final SettlementRequestOrderRepository settlementRequestOrderRepository;
    private final SettlementRequestOrderItemRepository settlementRequestOrderItemRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;
    private final DeliveryBookingFeeRepository deliveryBookingFeeRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final ModelMapper modelMapper;

    public DeliverySettlementDto toDto(SettlementRequest settlement) {
        if (settlement == null) return null;
        var settlementFee = settlement.getFee();
        var dto = new DeliverySettlementDto()
            .setId(settlement.getId())
            .setVersion(settlement.getVersion())
            .setDeliveryId(settlement.getDeliveryId())
            .setType(settlement.getType())
            .setContractAmount(settlementFee.getContractAmount())
            .setTotalAmount(settlementFee.getTotalAmount())
            .setSettlementAmount(settlementFee.getSettlementAmount())
            .setOtherAmount(settlementFee.getOtherAmount())
            .setDeductionAmount(settlementFee.getDeductionAmount())
            .setAdditionAmount(settlementFee.getAdditionAmount())
            .setPaidAmount(settlementFee.getPaidAmount())
            .setStatus(settlement.getStatus())
            .setCurrency(settlement.getCurrency())
            .setPaymentMethod(settlement.getPaymentMethod())
            .setOtherFeeSettled(settlement.getOtherFeeSettled())
            .setCreateAt(settlement.getCreateAt())
            .setUpdateAt(settlement.getUpdateAt());

        if (settlement.getDeliveryId() != null) {
            deliveryBookingRepository.findById(settlement.getDeliveryId()).ifPresent(deliveryBooking -> dto.setDeliveryOrderNo(deliveryBooking.getNo() != null ? deliveryBooking.getNo().toString() : null));
            bulkShipmentRepository.findById(settlement.getDeliveryId()).ifPresent(shipment -> {
                var factoryId = shipment.getBulkOrder() != null && shipment.getBulkOrder().getFactory() != null ? shipment.getBulkOrder().getFactory().getId() : null;
                dto.setFactory(Optional.ofNullable(factoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
            });
        }

        if (settlement.getCustomer() != null) {
            dto.setCustomer(modelMapper.map(settlement.getCustomer(), CustomerVo.class));
        }

        List<SettlementRequestOrder> orders = settlementRequestOrderRepository.findBySettlementId(settlement.getId());
        dto.setOrders(CollectionUtils.isNotEmpty(orders) ? orders.stream().map(this::toOrderDto).toList() : Collections.emptyList());

        return dto;
    }

    public List<DeliverySettlementItemDto> toItemDtos(SettlementRequest settlement, Long settlementOrderId) {
        if (settlement == null || CollectionUtils.isEmpty(settlement.getItems())) {
            return Collections.emptyList();
        }

        Map<Long, SettlementRequestOrderItem> orderItemMap = new HashMap<>();
        if (settlementOrderId != null) {
            var orderItems = settlementRequestOrderItemRepository.findByOrderId(settlementOrderId);
            orderItems.forEach(orderItem -> {
                if (orderItem.getDeliveryItemId() != null) {
                    orderItemMap.put(orderItem.getDeliveryItemId(), orderItem);
                }
            });
        }

        var shipment = settlement.getDeliveryId() != null ? bulkShipmentRepository.findById(settlement.getDeliveryId()).orElse(null) : null;
        return settlement.getItems().stream()
            .map(item -> {
                BigDecimal quantity = null;
                BigDecimal price = null;
                if (shipment != null && item.getBulkOrderId() != null && item.getBulkOrderId().equals(shipment.getBulkOrder() != null ? shipment.getBulkOrder().getId() : null)) {
                    quantity = shipment.getQuantity() != null ? BigDecimal.valueOf(shipment.getQuantity()) : null;
                    price = shipment.getBulkOrder() != null && shipment.getBulkOrder().getUnitPrice() != null ? shipment.getBulkOrder().getUnitPrice() : null;
                }
                AtomicReference<String> feeType = new AtomicReference<>();
                AtomicReference<BigDecimal> expectedAmount = new AtomicReference<>();
                AtomicReference<String> feeRemark = new AtomicReference<>();
                if (item.getDeliveryItemId() != null) {
                    deliveryBookingFeeRepository.findById(item.getDeliveryItemId()).ifPresent(deliveryBookingFee -> {
                        feeType.set(deliveryBookingFee.getFeeType());
                        expectedAmount.set(deliveryBookingFee.getExpectedAmount());
                        feeRemark.set(deliveryBookingFee.getRemark());
                    });
                }
                var dto = new DeliverySettlementItemDto()
                    .setId(item.getId())
                    .setSettlementId(settlement.getId())
                    .setBulkOrderId(item.getBulkOrderId())
                    .setDeliveryItemId(item.getDeliveryItemId())
                    .setSettledQuantity(item.getSettledQuantity())
                    .setSettledAmount(item.getSettledAmount())
                    .setQuantity(quantity)
                    .setPrice(price)
                    .setFeeType(feeType.get())
                    .setExpectedAmount(expectedAmount.get())
                    .setFeeRemark(feeRemark.get())
                    .setBulkOrder(Optional.ofNullable(item.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null));

                if (settlementOrderId != null && item.getDeliveryItemId() != null) {
                    var orderItem = orderItemMap.get(item.getDeliveryItemId());
                    if (orderItem != null) {
                        dto.setSettlementOrderItemId(orderItem.getId())
                            .setAdjustedPrice(orderItem.getPrice())
                            .setAdjustedQuantity(orderItem.getQuantity())
                            .setAdjustedRemark(orderItem.getRemark());
                    }
                }

                return dto;
            })
            .toList();
    }

    public SettlementRequestOrderDto toOrderDto(SettlementRequestOrder order) {
        if (order == null) {
            return null;
        }
        var fee = order.getFee();
        return new SettlementRequestOrderDto()
            .setId(order.getId())
            .setVersion(order.getVersion())
            .setNo(order.getNo() != null ? order.getNo().toString() : null)
            .setSettlementId(order.getSettlementRequest() != null ? order.getSettlementRequest().getId() : null)
            .setPaymentOrderId(order.getPaymentOrderId())
            .setType(order.getType())
            .setTotalAmount(fee != null ? fee.getTotalAmount() : null)
            .setAmount(fee != null ? fee.getAmount() : null)
            .setOtherAmount(fee != null ? fee.getOtherAmount() : null)
            .setDeductionAmount(fee != null ? fee.getDeductionAmount() : null)
            .setAdditionAmount(fee != null ? fee.getAdditionAmount() : null)
            .setCurrency(order.getCurrency())
            .setPaymentMethod(order.getPaymentMethod())
            .setStatus(order.getStatus())
            .setHasOtherFee(order.getHasOtherFee())
            .setRemark(order.getRemark())
            .setCreateAt(order.getCreateAt())
            .setUpdateAt(order.getUpdateAt());
    }

    public List<BulkOrderVo> toBulkOrderVo(List<Long> bulkOrderIds) {
        if (bulkOrderIds == null || bulkOrderIds.isEmpty()) return Collections.emptyList();
        return bulkOrderRepository.findAllById(bulkOrderIds).stream().map(o -> modelMapper.map(o, BulkOrderVo.class)).toList();
    }

    public List<ProductionSettlementOtherFeeDto> toOtherFeeDtos(List<ProductionContractItemFee> otherFees, Long settlementId) {
        if (otherFees == null || otherFees.isEmpty()) return Collections.emptyList();
        return otherFees.stream().map(fee -> {
            var bulkOrderVo = Optional.ofNullable(fee.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null);
            return new ProductionSettlementOtherFeeDto()
                .setId(fee.getId())
                .setSettlementId(settlementId)
                .setFeeType(fee.getFeeType())
                .setAmount(fee.getAmount())
                .setOtherFeeDesc(fee.getRemark())
                .setBulkOrderNo(bulkOrderVo != null && bulkOrderVo.getNo() != null ? bulkOrderVo.getNo().toString() : null);
        }).toList();
    }
}
