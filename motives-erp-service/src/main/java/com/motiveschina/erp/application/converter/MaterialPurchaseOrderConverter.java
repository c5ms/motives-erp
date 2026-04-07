package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseOrderItemDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SasNptsEmlHeadVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderItem;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseOrderConverter {

    private final ModelMapper modelMapper;

    public MaterialPurchaseOrderDto toDto(MaterialPurchaseOrder order) {
        if (order == null) return null;
        SasNptsEmlHeadVo planEmlHeadVo = null;
        Long planEmlHeadId = null;
        if (order.getPlanEmlHead() != null) {
            planEmlHeadId = order.getPlanEmlHead().getId();
            var vo = new SasNptsEmlHeadVo();
            vo.setId(order.getPlanEmlHead().getId());
            vo.setEmlNo(order.getPlanEmlHead().getEmlNo());
            vo.setEmlType(order.getPlanEmlHead().getEmlType());
            vo.setBizopEtpsNm(order.getPlanEmlHead().getBizopEtpsNm());
            planEmlHeadVo = vo;
        }
        return modelMapper.map(order, MaterialPurchaseOrderDto.class)
            .setCustomerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(order.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setStyleId(order.getStyle() != null ? order.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(order.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null))
            .setPlanFactoryId(order.getPlanFactory() != null ? order.getPlanFactory().getId() : null)
            .setPlanFactory(Optional.ofNullable(order.getPlanFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setPlanEmlHeadId(planEmlHeadId)
            .setPlanEmlHead(planEmlHeadVo)
            .setItems(toItemDtos(order.getItems()));
    }

    private List<MaterialPurchaseOrderItemDto> toItemDtos(List<MaterialPurchaseOrderItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public MaterialPurchaseOrderItemDto toItemDto(MaterialPurchaseOrderItem item) {
        if (item == null) return null;
        return modelMapper.map(item, MaterialPurchaseOrderItemDto.class)
            .setMaterialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .setMaterial(Optional.ofNullable(item.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setSupplierId(item.getSupplier() != null ? item.getSupplier().getId() : null)
            .setSupplier(Optional.ofNullable(item.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null));
    }

}
