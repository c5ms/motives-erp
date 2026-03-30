package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.ProductionSettlementFeeDto;
import com.motiveschina.erp.domain.settlement.ProductionSettlementFee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductionSettlementV2FeeConverter {

    public ProductionSettlementFeeDto toDto(ProductionSettlementFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, ProductionSettlementFeeDto.class);
        if (fee.getSettlement() != null) {
            dto.setSettlementId(fee.getSettlement().getId());
        }
        if (fee.getShipment() != null) {
            dto.setShipmentId(fee.getShipment().getId());
            if (fee.getShipment().getNo() != null) {
                dto.setShipmentNo(fee.getShipment().getNo().toString());
            }
        }
        return dto;
    }

    public ProductionSettlementFee toEntity(ProductionSettlementFeeDto dto) {
        if (dto == null) return null;
        return BeanUtil.copyProperties(dto, ProductionSettlementFee.class);
    }
}