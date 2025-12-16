package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.PurchaseSettlementDto;
import com.motiveschina.erp.domain.financial.Settlement;
import com.motiveschina.erp.domain.financial.SettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseSettlementConverter {

    private final SettlementRepository settlementRepository;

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
        return PurchaseSettlementDto.builder()
            .id(settlement.getId())
            .version(settlement.getVersion())
            .purchaseOrderId(settlement.getPurchaseOrderId())
            .purchaseOrderNo(settlement.getPurchaseOrderNo())
            .purchaseContractNo(settlement.getPurchaseContractNo())
            .type(settlement.getType())
            .contractAmount(settlement.getContractAmount())
            .totalAmount(settlement.getTotalAmount())
            .deductionAmount(settlement.getDeductionAmount())
            .additionAmount(settlement.getAdditionAmount())
            .payableAmount(settlement.getPayableAmount())
            .paidAmount(settlement.getPaidAmount())
            .unpaidAmount(settlement.getUnpaidAmount())
            .pendingAmount(settlement.getPendingAmount())
            .status(settlement.getStatus())
            .currency(settlement.getCurrency())
            .paymentMethod(settlement.getPaymentMethod())
            .createAt(settlement.getCreateAt())
            .updateAt(settlement.getUpdateAt())
            .build();
    }
}


