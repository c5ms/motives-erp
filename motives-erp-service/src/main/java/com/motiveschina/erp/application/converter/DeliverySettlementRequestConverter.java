package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.logistics.order.DeliveryOrderRepository;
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
    private final DeliveryOrderRepository deliveryOrderRepository;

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
            deliveryOrderRepository.findById(settlement.getDeliveryId()).ifPresent(deliveryOrder -> {
                builder.deliveryOrderNo(deliveryOrder.getNo() != null ? deliveryOrder.getNo().toString() : null);
                builder.invoiceNos(deliveryOrder.getInvoiceNos() != null ? deliveryOrder.getInvoiceNos() : Collections.emptyList());
                builder.destinationPort(deliveryOrder.getDestinationPort());
            });
            bulkShipmentRepository.findById(settlement.getDeliveryId()).ifPresent(shipment -> {
                builder.deliveryNo(shipment.getNo() != null ? shipment.getNo().toString() : null);
                if (CollectionUtils.isNotEmpty(shipment.getItems())) {
                    var firstFactoryId = shipment.getItems().stream()
                        .map(BulkShipmentItem::getFactory)
                        .filter(f -> f != null && f.getId() != null)
                        .findFirst()
                        .map(f -> f.getId())
                        .orElse(null);
                    builder.factory(factoryConverter.toVo(firstFactoryId).orElse(null));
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
        var itemsMap = shipment != null && CollectionUtils.isNotEmpty(shipment.getItems())
            ? shipment.getItems().stream().collect(Collectors.toMap(BulkShipmentItem::getId, item -> item))
            : Collections.<Long, BulkShipmentItem>emptyMap();

        return settlement.getItems().stream()
            .map(item -> {
                var shipmentItem = Optional.ofNullable(item.getDeliveryItemId())
                    .map(itemsMap::get)
                    .orElse(null);
                var quantity = shipmentItem != null && shipmentItem.getQuantity() != null
                    ? BigDecimal.valueOf(shipmentItem.getQuantity()) : null;
                var price = shipmentItem != null && shipmentItem.getBulkOrder() != null && shipmentItem.getBulkOrder().getUnitPrice() != null
                    ? shipmentItem.getBulkOrder().getUnitPrice() : null;

                var builder = DeliverySettlementItemDto.builder()
                    .id(item.getId())
                    .settlementId(settlement.getId())
                    .bulkOrderId(item.getBulkOrderId())
                    .deliveryItemId(item.getDeliveryItemId())
                    .settledQuantity(item.getSettledQuantity())
                    .quantity(quantity)
                    .price(price)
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

    public SettlementRequestOrderFeeDetailDto toFeeDetailDto(SettlementRequestOrderFeeDetail detail) {
        if (detail == null) {
            return null;
        }
        return SettlementRequestOrderFeeDetailDto.builder()
            .id(detail.getId())
            .version(detail.getVersion())
            .settlementOrderId(detail.getSettlementOrderId())
            .settlementOrderItemId(detail.getSettlementRequestOrderItem() != null ? detail.getSettlementRequestOrderItem().getId() : null)
            .bulkOrderId(detail.getBulkOrderId())
            .name(detail.getName())
            .type(detail.getType())
            .fee(detail.getFee())
            .remark(detail.getRemark())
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
