package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestItemDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestItem;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MaterialRequestConverter {
    private final ModelMapper modelMapper;

    public MaterialRequestDto toDto(MaterialRequest plan) {
        if (plan == null) return null;
        var qty = plan.getQuantity();
        var dto = modelMapper.map(plan, MaterialRequestDto.class)
            .setDemandQty(qty.getDemandQty())
            .setPurchaseQty(qty.getPurchaseQty())
            .setTransferQty(qty.getTransferQty())
            .setPendingQty(qty.getPendingQty());

        if (plan.getItems() != null) {
            dto.setItems(plan.getItems().stream()
                .map(this::toBatchDto)
                .toList());
        }
        return dto;
    }

    private MaterialRequestItemDto toBatchDto(MaterialRequestItem item) {
        var dto = modelMapper.map(item, MaterialRequestItemDto.class);
        dto.setMaterialRequestId(item.getMaterialRequest() != null ? item.getMaterialRequest().getId() : null);
        if (item.getVasBomItem() != null) {
            dto.setVasBomItem(modelMapper.map(item.getVasBomItem(), VasBomItemVo.class));
        }
        return dto;
    }
}
