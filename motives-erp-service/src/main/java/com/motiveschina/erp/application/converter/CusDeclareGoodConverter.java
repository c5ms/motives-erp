package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CusDeclareGoodDto;
import com.motiveschina.erp.domain.shipment.singwindow.CusDeclareGood;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CusDeclareGoodConverter {

    public CusDeclareGoodDto toDto(CusDeclareGood good) {
        var dto = new CusDeclareGoodDto();
        dto.setId(good.getId());
        dto.setGdsNo(good.getGdsNo());
        dto.setGdsHsCode(good.getGdsHsCode());
        dto.setGdsName(good.getGdsName());
        dto.setGdsModelDesc(good.getGdsModelDesc());
        dto.setDeclQty(good.getDeclQty());
        dto.setDeclUnit(good.getDeclUnit());
        dto.setDeclCurr(good.getDeclCurr());
        dto.setDeclPrice(good.getDeclPrice());
        dto.setDeclPriceTotal(good.getDeclPriceTotal());
        dto.setOriginCountry(good.getOriginCountry());
        dto.setHsCode(good.getGdsHsCode());
        dto.setDeclarationName(good.getGdsName());
        dto.setGdsModelDesc(good.getGdsModelDesc());
        dto.setStuff(good.getStuff());
        dto.setGoodsSpec(good.getGoodsSpec());
        dto.setGoodsModel(good.getGoodsModel());
        dto.setGoodsBrand(good.getGoodsBrand());
        dto.setUnit(good.getDeclUnit());
        dto.setDomesticSource(good.getDestPlaceCode());
        dto.setStyleId(good.getStyleId());
        dto.setMaterialId(good.getMaterialId());
        return dto;
    }
}
