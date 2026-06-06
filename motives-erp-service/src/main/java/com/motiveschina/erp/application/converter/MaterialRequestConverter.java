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
        var dto = modelMapper.map(plan, MaterialRequestDto.class);

        if (plan.getItems() != null) {
            dto.setItems(plan.getItems().stream()
                .map(this::toBatchDto)
                .toList());
        }
        if (plan.getPurchasePosition() != null) {
            dto.setPurchasePositionId(plan.getPurchasePosition().getId());
        }
        return dto;
    }

    public java.util.List<MaterialRequestDto> toDtoList(java.util.List<MaterialRequest> plans) {
        if (plans == null) return java.util.List.of();
        return plans.stream().map(this::toDto).toList();
    }

    private MaterialRequestItemDto toBatchDto(MaterialRequestItem item) {
        var dto = modelMapper.map(item, MaterialRequestItemDto.class);
        dto.setMaterialRequestId(item.getMaterialRequest() != null ? item.getMaterialRequest().getId() : null);
        if (item.getBulkOrderItem() != null) {
            dto.setBulkOrderItem(modelMapper.map(item.getBulkOrderItem(), BulkOrderItemVo.class));
        }
        if (item.getVasBomItem() != null) {
            dto.setVasBomItem(modelMapper.map(item.getVasBomItem(), VasBomItemVo.class));
        }
        return dto;
    }
}
