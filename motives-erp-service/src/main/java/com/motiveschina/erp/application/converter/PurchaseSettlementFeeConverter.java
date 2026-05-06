package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementFeeDto;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementFee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PurchaseSettlementFeeConverter {

    public PurchaseSettlementFeeDto toDto(PurchaseSettlementFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, PurchaseSettlementFeeDto.class);
        if (fee.getPurchaseSettlement() != null) {
            dto.setPurchaseSettlementId(fee.getPurchaseSettlement().getId());
        }
        if (fee.getMaterialReceipt() != null) {
            dto.setMaterialReceiptId(fee.getMaterialReceipt().getId());
        }
        if (fee.getMaterialBatch() != null) {
            dto.setItemId(fee.getMaterialBatch().getId());
        }
        return dto;
    }
}
