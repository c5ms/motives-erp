package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialDevOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialDevOrderItemDto;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrder;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrderItem;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrderRepository;
import com.motiveschina.erp.domain.shared.no.No;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialDevOrderConverter {

    private final MaterialDevOrderRepository materialDevOrderRepository;
    private final CustomerConverter customerConverter;
    private final SupplierConverter supplierConverter;

    public Optional<MaterialDevOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialDevOrderRepository.findByIdWithItems(id).map(this::toDto);
    }

    public Optional<MaterialDevOrderDto> toDtoByNo(No no) {
        return materialDevOrderRepository.findByNo(no).map(this::toDto);
    }

    public MaterialDevOrderDto toDto(MaterialDevOrder order) {
        if (order == null) {
            return null;
        }
        var dto = MaterialDevOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .no(order.getNo())
            .category(order.getCategory())
            .applyCategory(order.getApplyCategory())
            .styleNo(order.getStyleNo())
            .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .customer(customerConverter.toVo(order.getCustomer() != null ? order.getCustomer().getId() : null).orElse(null))
            .customerDesignatedMaterial(order.getCustomerDesignatedMaterial())
            .amount(order.getAmount())
            .quantity(order.getQuantity())
            .expectedDeliveryDate(order.getExpectedDeliveryDate())
            .currency(order.getCurrency())
            .businessRemark(order.getBusinessRemark())
            .devRemark(order.getDevRemark())
            .status(order.getStatus())
            .createAt(order.getCreateAt())
            .updateAt(order.getUpdateAt())
            .build();
        dto.setItems(toItemDtos(order.getItems()));
        return dto;
    }

    public MaterialDevOrderDto toSimpleDto(MaterialDevOrder order) {
        if (order == null) {
            return null;
        }
        return MaterialDevOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .no(order.getNo())
            .category(order.getCategory())
            .applyCategory(order.getApplyCategory())
            .styleNo(order.getStyleNo())
            .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .customer(customerConverter.toVo(order.getCustomer() != null ? order.getCustomer().getId() : null).orElse(null))
            .customerDesignatedMaterial(order.getCustomerDesignatedMaterial())
            .amount(order.getAmount())
            .quantity(order.getQuantity())
            .expectedDeliveryDate(order.getExpectedDeliveryDate())
            .currency(order.getCurrency())
            .businessRemark(order.getBusinessRemark())
            .devRemark(order.getDevRemark())
            .status(order.getStatus())
            .createAt(order.getCreateAt())
            .updateAt(order.getUpdateAt())
            .build();
    }

    private List<MaterialDevOrderItemDto> toItemDtos(List<MaterialDevOrderItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream().map(this::toItemDto).collect(Collectors.toList());
    }

    public MaterialDevOrderItemDto toItemDto(MaterialDevOrderItem item) {
        if (item == null) {
            return null;
        }
        return MaterialDevOrderItemDto.builder()
            .id(item.getId())
            .devRequirement(item.getDevRequirement())
            .color(item.getColor())
            .sampleQty(item.getSampleQty())
            .unitConsumption(item.getUnitConsumption())
            .useUnit(item.getUseUnit())
            .demandQty(item.getDemandQty())
            .applyQty(item.getApplyQty())
            .sampleCategory(item.getSampleCategory())
            .supplierId(item.getSupplier() != null ? item.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(item.getSupplier() != null ? item.getSupplier().getId() : null).orElse(null))
            .materialCode(item.getMaterialCode())
            .deliveryDate(item.getDeliveryDate())
            .settlementMethod(item.getSettlementMethod())
            .invoiceType(item.getInvoiceType())
            .currency(item.getCurrency())
            .bulkUnitPrice(item.getBulkUnitPrice())
            .sampleUnitPrice(item.getSampleUnitPrice())
            .sampleFee(item.getSampleFee())
            .pilotRunFee(item.getPilotRunFee())
            .plateFee(item.getPlateFee())
            .otherFee(item.getOtherFee())
            .savedAmount(item.getSavedAmount())
            .sampleFeeTotal(item.getSampleFeeTotal())
            .sampleFeeApplyAmount(item.getSampleFeeApplyAmount())
            .remark(item.getRemark())
            .build();
    }
}
