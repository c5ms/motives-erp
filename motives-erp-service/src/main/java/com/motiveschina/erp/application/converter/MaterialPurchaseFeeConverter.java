package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseFeeDto;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseFee;
import org.springframework.stereotype.Component;

@Component
public class MaterialPurchaseFeeConverter {

    public MaterialPurchaseFeeDto toDto(MaterialPurchaseFee fee) {
        if (fee == null) {
            return null;
        }
        var dto = BeanUtil.copyProperties(fee, MaterialPurchaseFeeDto.class);
        if (fee.getBulkOrder() != null) {
            dto.setBulkOrderId(fee.getBulkOrder().getId());
        }
        return dto;
    }
}
