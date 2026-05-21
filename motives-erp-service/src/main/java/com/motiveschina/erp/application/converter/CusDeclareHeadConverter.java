package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CusDeclareHeadDto;
import com.motiveschina.erp.domain.shipment.singwindow.CusDeclareHead;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CusDeclareHeadConverter {

    private final CusDeclareGoodConverter cusDeclareGoodConverter;

    public CusDeclareHeadDto toDto(CusDeclareHead head) {
        var dto = new CusDeclareHeadDto();
        dto.setInvNo(head.getInvNo());
        dto.setDecNo(head.getDecNo());
        dto.setInputEtpsName(head.getInputEtpsName());
        dto.setInputEtpsCode(head.getInputEtpsCode());
        dto.setInputEtpsCodeScc(head.getInputEtpsCodeScc());
        dto.setDclEtpsName(head.getDclEtpsName());
        dto.setDclEtpsCode(head.getDclEtpsCode());
        dto.setDclEtpsCodeSccd(head.getDclEtpsCodeSccd());
        dto.setDeclareErName(head.getDeclareErName());
        dto.setTradeName(head.getTradeName());
        dto.setTradeCode(head.getTradeCode());
        dto.setTradeCodeScc(head.getTradeCodeScc());
        dto.setOverseasConsigneeName(head.getOverseasConsigneeName());
        dto.setOverseasConsigneeAddress(head.getOverseasConsigneeAddress());
        dto.setOverseasConsignorName(head.getOverseasConsignorName());
        dto.setOverseasConsignorAddress(head.getOverseasConsignorAddress());
        dto.setTradeCountry(head.getTradeCountry());
        dto.setTradeAreaCode(head.getTradeAreaCode());
        dto.setDespPortCode(head.getDespPortCode());
        dto.setDistinatePort(head.getDistinatePort());
        dto.setEntyPortCode(head.getEntyPortCode());
        dto.setCustomMaster(head.getCustomMaster());
        dto.setIeCustom(head.getIeCustom());
        dto.setIeDate(head.getIeDate());
        dto.setIeFlag(head.getIeFlag());
        dto.setTrafMode(head.getTrafMode());
        dto.setTrafName(head.getTrafName());
        dto.setVoyNo(head.getVoyNo());
        dto.setBillNo(head.getBillNo());
        dto.setSupeMode(head.getSupeMode());
        dto.setCutMode(head.getCutMode());
        dto.setTransMode(head.getTransMode());
        dto.setFeeCurr(head.getFeeCurr());
        dto.setFeeMark(head.getFeeMark());
        dto.setFeeRate(head.getFeeRate());
        dto.setInsurCurr(head.getInsurCurr());
        dto.setInsurMark(head.getInsurMark());
        dto.setInsurRate(head.getInsurRate());
        dto.setOtherCurr(head.getOtherCurr());
        dto.setOtherMark(head.getOtherMark());
        dto.setOtherRate(head.getOtherRate());
        dto.setWrapType(head.getWrapType());
        dto.setPackNm(head.getPackNm());
        dto.setGrossWet(head.getGrossWet());
        dto.setNetWt(head.getNetWt());
        dto.setGoodsPlace(head.getGoodsPlace());
        dto.setManualNo(head.getManualNo());
        dto.setRltManualNo(head.getRltManualNo());
        dto.setLicenseNo(head.getLicenseNo());
        dto.setContrNo(head.getContrNo());
        dto.setApprNo(head.getApprNo());
        dto.setMarkNo(head.getMarkNo());
        dto.setRemark(head.getRemark());
        if (head.getCusDeclareGoods() != null) {
            dto.setCusDeclareGoods(head.getCusDeclareGoods().stream()
                .map(cusDeclareGoodConverter::toDto)
                .collect(Collectors.toList()));
        }
        return dto;
    }
}
