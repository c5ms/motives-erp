package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementFeeDto;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlementFee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseSettlementFeeConverter {

    public MaterialPurchaseSettlementFeeDto toDto(MaterialPurchaseSettlementFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, MaterialPurchaseSettlementFeeDto.class);
        if (fee.getSettlement() != null) {
            dto.setSettlementId(fee.getSettlement().getId());
        }
        if (fee.getReceipt() != null) {
            dto.setReceiptId(fee.getReceipt().getId());
        }
        if (fee.getItem() != null) {
            dto.setItemId(fee.getItem().getId());
        }
        return dto;
    }

    public MaterialPurchaseSettlementFee toEntity(MaterialPurchaseSettlementFeeDto dto) {
        if (dto == null) return null;
        return BeanUtil.copyProperties(dto, MaterialPurchaseSettlementFee.class);
    }
}