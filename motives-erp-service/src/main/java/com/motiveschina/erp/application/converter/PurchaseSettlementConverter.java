package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementItemDto;
import com.motiveschina.erp.domain.financial.Settlement;
import com.motiveschina.erp.domain.financial.SettlementRepository;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseDetailRepository;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseSettlementConverter {

    private final SettlementRepository settlementRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final MaterialPurchaseDetailRepository materialPurchaseDetailRepository;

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
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var settlementFee = settlement.getSettlementFee();
        var builder = PurchaseSettlementDto.builder()
            .id(settlement.getId())
            .version(settlement.getVersion())
            .purchaseOrderId(settlement.getPurchaseOrderId())
            .purchaseOrderNo(settlement.getPurchaseOrderNo())
            .purchaseContractNo(settlement.getPurchaseContractNo())
            .type(settlement.getType())
            .contractAmount(settlementFee.getContractAmount())
            .totalAmount(settlementFee.getTotalAmount())
            .deductionAmount(settlementFee.getDeductionAmount())
            .additionAmount(settlementFee.getAdditionAmount())
            .payableAmount(settlementFee.getPayableAmount())
            .paidAmount(settlementFee.getPaidAmount())
            .unpaidAmount(settlementFee.getUnpaidAmount())
            .pendingAmount(settlementFee.getPendingAmount())
            .status(settlement.getStatus())
            .currency(settlement.getCurrency())
            .paymentMethod(settlement.getPaymentMethod())
            .createAt(settlement.getCreateAt())
            .updateAt(settlement.getUpdateAt());

        if (settlement.getPurchaseOrderId() != null) {
            materialPurchaseOrderRepository.findById(settlement.getPurchaseOrderId())
                .ifPresent(order -> builder
                    .supplier(supplierConverter.toVo(order.getSupplier() != null ? order.getSupplier().getId() : null).orElse(null))
                    .customer(customerConverter.toVo(order.getCustomer() != null ? order.getCustomer().getId() : null).orElse(null)));
        }

        return builder.build();
    }

    public List<PurchaseSettlementItemDto> toItemDtos(Settlement settlement) {
        if (settlement == null || CollectionUtils.isEmpty(settlement.getItems())) {
            return Collections.emptyList();
        }
        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        return settlement.getItems().stream()
            .map(item -> {
                var detail = Optional.ofNullable(item.getPurchaseOrderItemId())
                    .flatMap(materialPurchaseDetailRepository::findById)
                    .orElse(null);
                return PurchaseSettlementItemDto.builder()
                    .id(item.getId())
                    .settlementId(settlement.getId())
                    .salesOrderId(item.getSalesOrderId())
                    .purchaseOrderItemId(item.getPurchaseOrderItemId())
                    .settledQuantity(item.getSettledQuantity())
                    .materialRequirementId(detail != null ? detail.getMaterialRequirementId() : null)
                    .salesOrderItemId(detail != null ? detail.getSalesOrderItemId() : null)
                    .quantity(detail != null ? detail.getQuantity() : null)
                    .price(detail != null ? detail.getPrice() : null)
                    .supplierMaterial(detail != null && detail.getSupplierMaterial() != null ? supplierMaterialConverter.toVo(detail.getSupplierMaterial()) : null)
                    .salesOrder(item.getSalesOrderId() != null ? salesOrderConverter.toVo(item.getSalesOrderId()).orElse(null) : null)
                    .build();
            })
            .collect(Collectors.toList());
    }
}

