package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementFeeAllocationDto;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementFeeAllocation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PurchaseSettlementFeeAllocationConverter {

    public PurchaseSettlementFeeAllocationDto toDto(PurchaseSettlementFeeAllocation allocation) {
        if (allocation == null) return null;
        var dto = BeanUtil.copyProperties(allocation, PurchaseSettlementFeeAllocationDto.class);
        if (allocation.getPurchaseSettlement() != null) {
            dto.setPurchaseSettlementId(allocation.getPurchaseSettlement().getId());
        }
        if (allocation.getMaterialBatch() != null) {
            dto.setMaterialBatchId(allocation.getMaterialBatch().getId());
        }
        return dto;
    }
}