package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.PurchaseContractItemDto;
import com.motiveschina.erp.domain.purchasev2.PurchaseContractItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseContractItemConverter {

    public PurchaseContractItemDto toDto(PurchaseContractItem item) {
        if (item == null) {
            return null;
        }

        return PurchaseContractItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .purchaseContractId(item.getPurchaseContract() != null ? item.getPurchaseContract().getId() : null)
            .scheduleId(item.getScheduleId())
            .salesOrderId(item.getSalesOrderId())
            .quantity(item.getQuantity())
            .price(item.getPrice())
            .totalAmountWithTax(item.getPurchaseFee() != null ? item.getPurchaseFee().getTotalAmountWithTax() : null)
            .totalAmount(item.getPurchaseFee() != null ? item.getPurchaseFee().getTotalAmount() : null)
            .taxAmount(item.getPurchaseFee() != null ? item.getPurchaseFee().getTaxAmount() : null)
            .build();
    }
}

