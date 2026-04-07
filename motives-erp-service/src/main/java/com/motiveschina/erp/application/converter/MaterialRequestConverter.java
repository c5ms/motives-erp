package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import org.springframework.stereotype.Component;

@Component
public class MaterialRequestConverter {

    public MaterialRequestDto toDto(MaterialRequest plan) {
        if (plan == null) return null;
        var qty = plan.getQuantity();
        var dto = BeanUtil.copyProperties(plan, MaterialRequestDto.class);
        dto.setDemandQty(qty.getDemandQty());
        dto.setPurchaseQty(qty.getPurchaseQty());
        dto.setTransferQty(qty.getTransferQty());
        dto.setPendingQty(qty.getPendingQty());
        return dto;
    }
}
