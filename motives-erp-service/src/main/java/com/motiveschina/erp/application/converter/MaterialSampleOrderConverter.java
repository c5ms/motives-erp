package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialSampleOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialSampleOrderItemDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.sample.MaterialSampleOrder;
import com.motiveschina.erp.domain.material.sample.MaterialSampleOrderItem;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialSampleOrderConverter {

    private final ModelMapper modelMapper;

    public MaterialSampleOrderDto toDto(MaterialSampleOrder order) {
        if (order == null) return null;
        return modelMapper.map(order, MaterialSampleOrderDto.class)
            .setCustomerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(order.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setStyleId(order.getStyle() != null ? order.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(order.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null))
            .setItems(toItemDtos(order.getItems()));
    }

    private List<MaterialSampleOrderItemDto> toItemDtos(List<MaterialSampleOrderItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public MaterialSampleOrderItemDto toItemDto(MaterialSampleOrderItem item) {
        if (item == null) return null;
        return modelMapper.map(item, MaterialSampleOrderItemDto.class)
            .setSupplierId(item.getSupplier() != null ? item.getSupplier().getId() : null)
            .setSupplier(Optional.ofNullable(item.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null));
    }
}
