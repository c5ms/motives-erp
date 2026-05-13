package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.ProductionSettlementFeeAllocationDto;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFeeAllocation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductionSettlementFeeAllocationConverter {

    public ProductionSettlementFeeAllocationDto toDto(ProductionSettlementFeeAllocation allocation) {
        if (allocation == null) return null;
        var dto = BeanUtil.copyProperties(allocation, ProductionSettlementFeeAllocationDto.class);
        if (allocation.getProductionSettlement() != null) {
            dto.setProductionSettlementId(allocation.getProductionSettlement().getId());
        }
        if (allocation.getShipment() != null) {
            dto.setShipmentId(allocation.getShipment().getId());
        }
        return dto;
    }
}