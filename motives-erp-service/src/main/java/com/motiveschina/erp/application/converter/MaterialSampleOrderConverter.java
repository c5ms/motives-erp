package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialSampleOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialSampleOrderItemDto;
import com.motiveschina.erp.domain.material.develop.MaterialSampleOrder;
import com.motiveschina.erp.domain.material.develop.MaterialSampleOrderItem;
import com.motiveschina.erp.domain.material.develop.MaterialSampleOrderRepository;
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
public class MaterialSampleOrderConverter {

    private final MaterialSampleOrderRepository materialSampleOrderRepository;
    private final CustomerConverter customerConverter;
    private final SupplierConverter supplierConverter;

    public Optional<MaterialSampleOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialSampleOrderRepository.findByIdWithItems(id).map(this::toDto);
    }

    public Optional<MaterialSampleOrderDto> toDtoByNo(No no) {
        return materialSampleOrderRepository.findByNo(no).map(this::toDto);
    }

    public MaterialSampleOrderDto toDto(MaterialSampleOrder order) {
        if (order == null) {
            return null;
        }
        var dto = MaterialSampleOrderDto.builder()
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

    public MaterialSampleOrderDto toSimpleDto(MaterialSampleOrder order) {
        if (order == null) {
            return null;
        }
        return MaterialSampleOrderDto.builder()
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

    private List<MaterialSampleOrderItemDto> toItemDtos(List<MaterialSampleOrderItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream().map(this::toItemDto).collect(Collectors.toList());
    }

    public MaterialSampleOrderItemDto toItemDto(MaterialSampleOrderItem item) {
        if (item == null) {
            return null;
        }
        return MaterialSampleOrderItemDto.builder()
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
