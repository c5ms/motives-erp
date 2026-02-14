package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFeeRepository;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.production.contract.ProductionContractItemFee;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeliverySettlementRequestConverter {

    private final SettlementRequestRepository settlementRequestRepository;
    private final SettlementRequestOrderRepository settlementRequestOrderRepository;
    private final SettlementRequestOrderItemRepository settlementRequestOrderItemRepository;
    private final FactoryConverter factoryConverter;
    private final CustomerConverter customerConverter;
    private final BulkOrderConverter bulkOrderConverter;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;
    private final DeliveryBookingFeeRepository deliveryBookingFeeRepository;

    public Optional<DeliverySettlementDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return settlementRequestRepository.findById(id).map(this::toDto);
    }

    public DeliverySettlementDto toDto(SettlementRequest settlement) {
        if (settlement == null) {
            return null;
        }
        var settlementFee = settlement.getFee();
        var builder = DeliverySettlementDto.builder()
            .id(settlement.getId())
            .version(settlement.getVersion())
            .deliveryId(settlement.getDeliveryId())
            .type(settlement.getType())
            .contractAmount(settlementFee.getContractAmount())
            .totalAmount(settlementFee.getTotalAmount())
            .settlementAmount(settlementFee.getSettlementAmount())
            .otherAmount(settlementFee.getOtherAmount())
            .deductionAmount(settlementFee.getDeductionAmount())
            .additionAmount(settlementFee.getAdditionAmount())
            .paidAmount(settlementFee.getPaidAmount())
            .status(settlement.getStatus())
            .currency(settlement.getCurrency())
            .paymentMethod(settlement.getPaymentMethod())
            .otherFeeSettled(settlement.getOtherFeeSettled())
            .createAt(settlement.getCreateAt())
            .updateAt(settlement.getUpdateAt());

        if (settlement.getDeliveryId() != null) {
            deliveryBookingRepository.findById(settlement.getDeliveryId()).ifPresent(deliveryBooking -> {
                builder.deliveryOrderNo(deliveryBooking.getNo() != null ? deliveryBooking.getNo().toString() : null);
            });
            bulkShipmentRepository.findById(settlement.getDeliveryId()).ifPresent(shipment -> {
                if (shipment.getBulkOrder() != null && shipment.getBulkOrder().getFactory() != null && shipment.getBulkOrder().getFactory().getId() != null) {
                    builder.factory(factoryConverter.toVo(shipment.getBulkOrder().getFactory().getId()).orElse(null));
                }
            });
        }

        if (settlement.getCustomer() != null) {
            builder.customer(customerConverter.toVo(settlement.getCustomer()));
        }

        List<SettlementRequestOrder> orders = settlementRequestOrderRepository.findBySettlementId(settlement.getId());
        if (CollectionUtils.isNotEmpty(orders)) {
            builder.orders(orders.stream()
                .map(this::toOrderDto)
                .collect(Collectors.toList()));
        } else {
            builder.orders(Collections.emptyList());
        }

        return builder.build();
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
                var builder = DeliverySettlementItemDto.builder()
                    .id(item.getId())
                    .settlementId(settlement.getId())
                    .bulkOrderId(item.getBulkOrderId())
                    .deliveryItemId(item.getDeliveryItemId())
                    .settledQuantity(item.getSettledQuantity())
                    .settledAmount(item.getSettledAmount())
                    .quantity(quantity)
                    .price(price)
                    .feeType(feeType.get())
                    .expectedAmount(expectedAmount.get())
                    .feeRemark(feeRemark.get())
                    .bulkOrder(item.getBulkOrderId() != null ? bulkOrderConverter.toVo(item.getBulkOrderId()).orElse(null) : null);

                if (settlementOrderId != null && item.getDeliveryItemId() != null) {
                    var orderItem = orderItemMap.get(item.getDeliveryItemId());
                    if (orderItem != null) {
                        builder.settlementOrderItemId(orderItem.getId())
                            .adjustedPrice(orderItem.getPrice())
                            .adjustedQuantity(orderItem.getQuantity())
                            .adjustedRemark(orderItem.getRemark());
                    }
                }

                return builder.build();
            })
            .collect(Collectors.toList());
    }

    public SettlementRequestOrderDto toOrderDto(SettlementRequestOrder order) {
        if (order == null) {
            return null;
        }
        var fee = order.getFee();
        return SettlementRequestOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .no(order.getNo() != null ? order.getNo().toString() : null)
            .settlementId(order.getSettlementRequest() != null ? order.getSettlementRequest().getId() : null)
            .paymentOrderId(order.getPaymentOrderId())
            .type(order.getType())
            .totalAmount(fee != null ? fee.getTotalAmount() : null)
            .amount(fee != null ? fee.getAmount() : null)
            .otherAmount(fee != null ? fee.getOtherAmount() : null)
            .deductionAmount(fee != null ? fee.getDeductionAmount() : null)
            .additionAmount(fee != null ? fee.getAdditionAmount() : null)
            .currency(order.getCurrency())
            .paymentMethod(order.getPaymentMethod())
            .status(order.getStatus())
            .hasOtherFee(order.getHasOtherFee())
            .remark(order.getRemark())
            .createAt(order.getCreateAt())
            .updateAt(order.getUpdateAt())
            .build();
    }

    public List<BulkOrderVo> toBulkOrderVo(List<Long> bulkOrderIds) {
        if (bulkOrderIds == null || bulkOrderIds.isEmpty()) {
            return Collections.emptyList();
        }
        var bulkOrders = bulkOrderRepository.findAllById(bulkOrderIds);
        return bulkOrders.stream()
            .map(bulkOrderConverter::toVo)
            .collect(Collectors.toList());
    }

    public List<ProductionSettlementOtherFeeDto> toOtherFeeDtos(List<ProductionContractItemFee> otherFees, Long settlementId) {
        if (otherFees == null || otherFees.isEmpty()) {
            return Collections.emptyList();
        }
        return otherFees.stream()
            .map(fee -> {
                var bulkOrderVo = fee.getBulkOrderId() != null ? bulkOrderConverter.toVo(fee.getBulkOrderId()).orElse(null) : null;
                return ProductionSettlementOtherFeeDto.builder()
                    .id(fee.getId())
                    .settlementId(settlementId)
                    .feeType(fee.getFeeType())
                    .amount(fee.getAmount())
                    .otherFeeDesc(fee.getRemark())
                    .bulkOrderNo(bulkOrderVo != null && bulkOrderVo.getNo() != null ? bulkOrderVo.getNo().toString() : null)
                    .build();
            })
            .collect(Collectors.toList());
    }
}
