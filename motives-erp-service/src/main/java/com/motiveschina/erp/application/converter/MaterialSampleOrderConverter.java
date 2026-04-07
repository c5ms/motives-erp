package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialSampleOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialSampleOrderItemDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.sample.MaterialSampleOrder;
import com.motiveschina.erp.domain.material.sample.MaterialSampleOrderItem;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
public class MaterialSampleOrderConverter {

    public MaterialSampleOrderDto toDto(MaterialSampleOrder order) {
        if (order == null) return null;
        var dto = BeanUtil.copyProperties(order, MaterialSampleOrderDto.class);
        dto.setCustomerId(order.getCustomer() != null ? order.getCustomer().getId() : null);
        dto.setCustomer(Optional.ofNullable(order.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setStyleId(order.getStyle() != null ? order.getStyle().getId() : null);
        dto.setStyle(Optional.ofNullable(order.getStyle()).map(s -> BeanUtil.copyProperties(s, StyleVo.class)).orElse(null));
        dto.setItems(toItemDtos(order.getItems()));
        return dto;
    }

    private List<MaterialSampleOrderItemDto> toItemDtos(List<MaterialSampleOrderItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public MaterialSampleOrderItemDto toItemDto(MaterialSampleOrderItem item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, MaterialSampleOrderItemDto.class);
        dto.setSupplierId(item.getSupplier() != null ? item.getSupplier().getId() : null);
        dto.setSupplier(Optional.ofNullable(item.getSupplier()).map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
        return dto;
    }
}
