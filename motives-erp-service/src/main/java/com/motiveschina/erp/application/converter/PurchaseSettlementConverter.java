package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.PurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementItemDto;
import com.motiveschina.erp.application.model.dto.SettlementOrderDto;
import com.motiveschina.erp.application.model.dto.SettlementOrderFeeDetailDto;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
import com.motiveschina.erp.domain.financial.Settlement;
import com.motiveschina.erp.domain.financial.SettlementOrder;
import com.motiveschina.erp.domain.financial.SettlementOrderItem;
import com.motiveschina.erp.domain.financial.SettlementOrderItemRepository;
import com.motiveschina.erp.domain.financial.SettlementOrderRepository;
import com.motiveschina.erp.domain.financial.SettlementOrderFeeDetail;
import com.motiveschina.erp.domain.financial.SettlementRepository;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseDetailRepository;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOtherFee;
import com.motiveschina.erp.domain.order.SalesOrderRepository;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementOtherFeeDto;
import com.motiveschina.erp.domain.purchasev2.PurchaseOtherFee;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseSettlementConverter {

    private final SettlementRepository settlementRepository;
    private final SettlementOrderRepository settlementOrderRepository;
    private final SettlementOrderItemRepository settlementOrderItemRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final MaterialPurchaseDetailRepository materialPurchaseDetailRepository;
    private final SupplierConverter supplierConverter;
    private final CustomerConverter customerConverter;
    private final SupplierMaterialConverter supplierMaterialConverter;
    private final SalesOrderConverter salesOrderConverter;
    private final SalesOrderRepository salesOrderRepository;

    public Optional<PurchaseSettlementDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return settlementRepository.findById(id).map(this::toDto);
    }

    public PurchaseSettlementDto toDto(Settlement settlement) {
        if (settlement == null) {
            return null;
        }
        var settlementFee = settlement.getFee();
        var builder = PurchaseSettlementDto.builder()
            .id(settlement.getId())
            .version(settlement.getVersion())
            .purchaserId(settlement.getPurchaserId())
            .purchaseCustomContractNo(settlement.getPurchaseCustomContractNo())
            .purchaseContractNo(settlement.getPurchaseContractNo())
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

        if (settlement.getPurchaserId() != null) {
            materialPurchaseOrderRepository.findById(settlement.getPurchaserId())
                .ifPresent(order -> builder
                    .supplier(supplierConverter.toVo(order.getSupplier() != null ? order.getSupplier().getId() : null).orElse(null))
                    .customer(customerConverter.toVo(order.getCustomer() != null ? order.getCustomer().getId() : null).orElse(null)));
        }

        List<SettlementOrder> orders = settlementOrderRepository.findBySettlementId(settlement.getId());
        if (CollectionUtils.isNotEmpty(orders)) {
            builder.orders(orders.stream()
                .map(this::toOrderDto)
                .collect(Collectors.toList()));
        } else {
            builder.orders(Collections.emptyList());
        }

        return builder.build();
    }

    public List<PurchaseSettlementItemDto> toItemDtos(Settlement settlement) {
        return toItemDtos(settlement, null);
    }

    public List<PurchaseSettlementItemDto> toItemDtos(Settlement settlement, Long settlementOrderId) {
        if (settlement == null || CollectionUtils.isEmpty(settlement.getItems())) {
            return Collections.emptyList();
        }

        java.util.Map<Long, SettlementOrderItem> orderItemMap = new HashMap<>();
        if (settlementOrderId != null) {
            var orderItems = settlementOrderItemRepository.findByOrderId(settlementOrderId);
            orderItems.forEach(orderItem -> {
                if (orderItem.getPurchaseItemId() != null) {
                    orderItemMap.put(orderItem.getPurchaseItemId(), orderItem);
                }
            });
        }

        return settlement.getItems().stream()
            .map(item -> {
                var detail = Optional.ofNullable(item.getPurchaseItemId())
                    .flatMap(materialPurchaseDetailRepository::findById)
                    .orElse(null);

                var builder = PurchaseSettlementItemDto.builder()
                    .id(item.getId())
                    .settlementId(settlement.getId())
                    .salesOrderId(item.getSalesOrderId())
                    .purchaseItemId(item.getPurchaseItemId())
                    .settledQuantity(item.getSettledQuantity())
                    .materialRequirementId(detail != null ? detail.getMaterialRequirementId() : null)
                    .salesOrderItemId(detail != null ? detail.getSalesOrderItemId() : null)
                    .quantity(detail != null ? detail.getQuantity() : null)
                    .price(detail != null ? detail.getPrice() : null)
                    .supplierMaterial(detail != null && detail.getSupplierMaterial() != null ? supplierMaterialConverter.toVo(detail.getSupplierMaterial()) : null)
                    .salesOrder(item.getSalesOrderId() != null ? salesOrderConverter.toVo(item.getSalesOrderId()).orElse(null) : null);

                if (settlementOrderId != null && item.getPurchaseItemId() != null) {
                    var orderItem = orderItemMap.get(item.getPurchaseItemId());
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

    public SettlementOrderDto toOrderDto(SettlementOrder order) {
        if (order == null) {
            return null;
        }
        var fee = order.getFee();
        return SettlementOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .no(order.getNo() != null ? order.getNo().toString() : null)
            .settlementId(order.getSettlement() != null ? order.getSettlement().getId() : null)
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

    public SettlementOrderFeeDetailDto toFeeDetailDto(SettlementOrderFeeDetail detail) {
        if (detail == null) {
            return null;
        }
        return SettlementOrderFeeDetailDto.builder()
            .id(detail.getId())
            .version(detail.getVersion())
            .settlementOrderId(detail.getSettlementOrder() != null ? detail.getSettlementOrder().getId() : null)
            .salesOrderId(detail.getSalesOrderId())
            .name(detail.getName())
            .type(detail.getType())
            .fee(detail.getFee())
            .remark(detail.getRemark())
            .build();
    }

    public List<SalesOrderVo> toSalesOrderVo(List<Long> salesOrderIds) {
        if (salesOrderIds == null || salesOrderIds.isEmpty()) {
            return Collections.emptyList();
        }
        var salesOrders = salesOrderRepository.findAllById(salesOrderIds);
        return salesOrders.stream()
            .map(salesOrderConverter::toVo)
            .collect(Collectors.toList());
    }

    public List<PurchaseSettlementOtherFeeDto> toOtherFeeDtos(List<PurchaseOtherFee> otherFees, Long settlementId) {
        if (otherFees == null || otherFees.isEmpty()) {
            return Collections.emptyList();
        }
        return otherFees.stream()
            .map(fee -> PurchaseSettlementOtherFeeDto.builder()
                .id(fee.getId())
                .settlementId(settlementId)
                .feeType(fee.getFeeType())
                .amount(fee.getOtherFee())
                .otherFeeDesc(fee.getOtherFeeDesc())
                .build())
            .collect(Collectors.toList());
    }
}

