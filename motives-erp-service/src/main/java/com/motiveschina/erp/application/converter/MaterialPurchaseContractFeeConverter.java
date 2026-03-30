package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractFeeDto;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractFee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseContractFeeConverter {

    public MaterialPurchaseContractFeeDto toDto(MaterialPurchaseContractFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, MaterialPurchaseContractFeeDto.class);
        if (fee.getContract() != null) {
            dto.setContractId(fee.getContract().getId());
        }
        return dto;
    }

    public MaterialPurchaseContractFee toEntity(MaterialPurchaseContractFeeDto dto) {
        if (dto == null) return null;
        return BeanUtil.copyProperties(dto, MaterialPurchaseContractFee.class);
    }
}