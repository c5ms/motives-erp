package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.PurchaseOrderFeeDto;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderFee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PurchaseOrderFeeConverter {

    public PurchaseOrderFeeDto toDto(PurchaseOrderFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, PurchaseOrderFeeDto.class);
        if (fee.getPurchaseOrder() != null) {
            dto.setOrderId(fee.getPurchaseOrder().getId());
        }
        return dto;
    }
}
