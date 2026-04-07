package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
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
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
public class MaterialPurchaseOrderConverter {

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
        var dto = BeanUtil.copyProperties(order, MaterialPurchaseOrderDto.class);
        dto.setCustomerId(order.getCustomer() != null ? order.getCustomer().getId() : null);
        dto.setCustomer(Optional.ofNullable(order.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setStyleId(order.getStyle() != null ? order.getStyle().getId() : null);
        dto.setStyle(Optional.ofNullable(order.getStyle()).map(s -> BeanUtil.copyProperties(s, StyleVo.class)).orElse(null));
        dto.setPlanFactoryId(order.getPlanFactory() != null ? order.getPlanFactory().getId() : null);
        dto.setPlanFactory(Optional.ofNullable(order.getPlanFactory()).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setPlanEmlHeadId(planEmlHeadId);
        dto.setPlanEmlHead(planEmlHeadVo);
        dto.setItems(toItemDtos(order.getItems()));
        return dto;
    }

    private List<MaterialPurchaseOrderItemDto> toItemDtos(List<MaterialPurchaseOrderItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public MaterialPurchaseOrderItemDto toItemDto(MaterialPurchaseOrderItem item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, MaterialPurchaseOrderItemDto.class);
        dto.setMaterialId(item.getMaterial() != null ? item.getMaterial().getId() : null);
        dto.setMaterial(Optional.ofNullable(item.getMaterial()).map(m -> BeanUtil.copyProperties(m, MaterialVo.class)).orElse(null));
        dto.setSupplierId(item.getSupplier() != null ? item.getSupplier().getId() : null);
        dto.setSupplier(Optional.ofNullable(item.getSupplier()).map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
        return dto;
    }

}
