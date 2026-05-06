package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.ProductionSettlementFeeDto;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductionSettlementFeeConverter {

    public ProductionSettlementFeeDto toDto(ProductionSettlementFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, ProductionSettlementFeeDto.class);
        if (fee.getProductionSettlement() != null) {
            dto.setProductionSettlementId(fee.getProductionSettlement().getId());
        }
        if (fee.getShipment() != null) {
            dto.setShipmentId(fee.getShipment().getId());
            if (fee.getShipment().getNo() != null) {
                dto.setShipmentNo(fee.getShipment().getNo().toString());
            }
        }
        return dto;
    }
}
