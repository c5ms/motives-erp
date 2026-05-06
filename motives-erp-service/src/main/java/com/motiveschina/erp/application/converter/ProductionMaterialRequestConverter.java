package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestItemDto;
import com.motiveschina.erp.application.model.vo.VasBomItemVo;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequest;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestItem;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductionMaterialRequestConverter {

    private final ModelMapper modelMapper;

    public ProductionMaterialRequestDto toDto(ProductionMaterialRequest request) {
        if (request == null) return null;
        var dto = modelMapper.map(request, ProductionMaterialRequestDto.class);
        if (request.getVasBomItem() != null) {
            dto.setVasBomItem(modelMapper.map(request.getVasBomItem(), VasBomItemVo.class));
        }
        if (request.getItems() != null) {
            dto.setItems(request.getItems().stream().map(this::toBatchDto).toList());
        }
        return dto;
    }

    public List<ProductionMaterialRequestDto> toDtoList(List<ProductionMaterialRequest> requests) {
        return requests.stream().map(this::toDto).toList();
    }

    private ProductionMaterialRequestItemDto toBatchDto(ProductionMaterialRequestItem item) {
        var dto = modelMapper.map(item, ProductionMaterialRequestItemDto.class);
        return dto;
    }
}
