package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestItemDto;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequest;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductionMaterialRequestConverter {

    public ProductionMaterialRequestDto toDto(ProductionMaterialRequest request) {
        if (request == null) return null;
        var dto = BeanUtil.copyProperties(request, ProductionMaterialRequestDto.class);
        if (request.getItems() != null) {
            dto.setItems(request.getItems().stream().map(this::toItemDto).toList());
        }
        return dto;
    }

    public List<ProductionMaterialRequestDto> toDtoList(List<ProductionMaterialRequest> requests) {
        return requests.stream().map(this::toDto).toList();
    }

    private ProductionMaterialRequestItemDto toItemDto(ProductionMaterialRequestItem item) {
        var dto = BeanUtil.copyProperties(item, ProductionMaterialRequestItemDto.class);
        return dto;
    }
}
