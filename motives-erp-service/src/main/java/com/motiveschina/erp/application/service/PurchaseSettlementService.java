package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.PurchaseSettlementDto;
import com.motiveschina.erp.application.model.query.PurchaseSettlementQuery;
import com.motiveschina.erp.domain.financial.Settlement;
import com.motiveschina.erp.domain.financial.SettlementFilter;
import com.motiveschina.erp.domain.financial.SettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PurchaseSettlementService {

    private final SettlementRepository settlementRepository;

    @Transactional(rollbackFor = Exception.class)
    public Settlement save(PurchaseSettlementDto dto) {
        var settlement = Optional.ofNullable(dto.getId())
            .map(settlementRepository::require)
            .orElseGet(Settlement::new);

        settlement.setPurchaseOrderId(dto.getPurchaseOrderId());
        settlement.setPurchaseOrderNo(dto.getPurchaseOrderNo());
        settlement.setPurchaseContractNo(dto.getPurchaseContractNo());
        settlement.setProductionOrderId(dto.getProductionOrderId());
        settlement.setDeliveryOrderId(dto.getDeliveryOrderId());
        settlement.setType(dto.getType());
        settlement.setContractAmount(dto.getContractAmount());
        settlement.setTotalAmount(dto.getTotalAmount());
        settlement.setDeductionAmount(dto.getDeductionAmount());
        settlement.setAdditionAmount(dto.getAdditionAmount());
        settlement.setPayableAmount(dto.getPayableAmount());
        settlement.setPaidAmount(dto.getPaidAmount());
        settlement.setUnpaidAmount(dto.getUnpaidAmount());
        settlement.setPendingAmount(dto.getPendingAmount());
        settlement.setStatus(dto.getStatus());
        settlement.setCurrency(dto.getCurrency());
        settlement.setPaymentMethod(dto.getPaymentMethod());

        return settlementRepository.save(settlement);
    }

    @Transactional(readOnly = true)
    public Page<Settlement> query(PurchaseSettlementQuery query, Pageable pageable) {
        var filter = SettlementFilter.builder()
            .purchaseOrderNo(query.getPurchaseOrderNo())
            .purchaseContractNo(query.getPurchaseContractNo())
            .type(query.getType())
            .status(query.getStatus())
            .build();
        return settlementRepository.query(filter, pageable);
    }
}

