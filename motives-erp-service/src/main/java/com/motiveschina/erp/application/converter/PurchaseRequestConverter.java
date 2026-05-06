package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.PurchaseRequestDto;
import com.motiveschina.erp.application.model.dto.PurchaseRequestItemDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SasNptsEmlHeadVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.purchase.request.PurchaseRequest;
import com.motiveschina.erp.domain.purchase.request.PurchaseRequestItem;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PurchaseRequestConverter {

    private final ModelMapper modelMapper;

    public PurchaseRequestDto toDto(PurchaseRequest request) {
        if (request == null) return null;
        SasNptsEmlHeadVo planEmlHeadVo = null;
        Long planEmlHeadId = null;
        if (request.getPlanEmlHead() != null) {
            planEmlHeadId = request.getPlanEmlHead().getId();
            var vo = new SasNptsEmlHeadVo();
            vo.setId(request.getPlanEmlHead().getId());
            vo.setEmlNo(request.getPlanEmlHead().getEmlNo());
            vo.setEmlType(request.getPlanEmlHead().getEmlType());
            vo.setBizopEtpsNm(request.getPlanEmlHead().getBizopEtpsNm());
            planEmlHeadVo = vo;
        }
        return modelMapper.map(request, PurchaseRequestDto.class)
            .setCustomerId(request.getCustomer() != null ? request.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(request.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setStyleId(request.getStyle() != null ? request.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(request.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null))
            .setPlanFactoryId(request.getPlanFactory() != null ? request.getPlanFactory().getId() : null)
            .setPlanFactory(Optional.ofNullable(request.getPlanFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setPlanEmlHeadId(planEmlHeadId)
            .setPlanEmlHead(planEmlHeadVo)
            .setItems(toItemDtos(request.getItems()));
    }

    private List<PurchaseRequestItemDto> toItemDtos(List<PurchaseRequestItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public PurchaseRequestItemDto toItemDto(PurchaseRequestItem item) {
        if (item == null) return null;
        return modelMapper.map(item, PurchaseRequestItemDto.class)
            .setMaterialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .setMaterial(Optional.ofNullable(item.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setSupplierId(item.getSupplier() != null ? item.getSupplier().getId() : null)
            .setSupplier(Optional.ofNullable(item.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null));
    }

}
