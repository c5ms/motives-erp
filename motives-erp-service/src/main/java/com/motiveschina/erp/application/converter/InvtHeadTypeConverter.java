package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.InvtHeadTypeDto;
import com.motiveschina.erp.application.model.dto.InvtListTypeDto;
import com.motiveschina.erp.domain.customs.sas.InvtHeadType;
import com.motiveschina.erp.domain.customs.sas.InvtListType;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class InvtHeadTypeConverter {

    public InvtHeadTypeDto toDto(InvtHeadType head) {
        return toDto(head, false);
    }

    public InvtHeadTypeDto toDetailDto(InvtHeadType head) {
        return toDto(head, true);
    }

    private InvtHeadTypeDto toDto(InvtHeadType head, boolean withChildren) {
        if (head == null) return null;
        InvtHeadTypeDto dto = new InvtHeadTypeDto();
        dto.setId(head.getId());
        dto.setVersion(head.getVersion());
        dto.setCreateAt(head.getCreateAt());
        dto.setUpdateAt(head.getUpdateAt());
        dto.setBondInvtNo(head.getBondInvtNo());
        dto.setSeqNo(head.getSeqNo());
        dto.setPutrecNo(head.getPutrecNo());
        dto.setEtpsInnerInvtNo(head.getEtpsInnerInvtNo());
        dto.setBizopEtpsSccd(head.getBizopEtpsSccd());
        dto.setBizopEtpsno(head.getBizopEtpsno());
        dto.setBizopEtpsNm(head.getBizopEtpsNm());
        dto.setRcvgdEtpsno(head.getRcvgdEtpsno());
        dto.setRvsngdEtpsSccd(head.getRvsngdEtpsSccd());
        dto.setRcvgdEtpsNm(head.getRcvgdEtpsNm());
        dto.setDclEtpsSccd(head.getDclEtpsSccd());
        dto.setDclEtpsno(head.getDclEtpsno());
        dto.setDclEtpsNm(head.getDclEtpsNm());
        dto.setInvtDclTime(head.getInvtDclTime());
        dto.setEntryDclTime(head.getEntryDclTime());
        dto.setEntryNo(head.getEntryNo());
        dto.setRltInvtNo(head.getRltInvtNo());
        dto.setRltPutrecNo(head.getRltPutrecNo());
        dto.setRltEntryNo(head.getRltEntryNo());
        dto.setImpexpPort(head.getImpexpPort());
        dto.setDclPlcCus(head.getDclPlcCus());
        dto.setImpexpMark(head.getImpexpMark());
        dto.setSupvMode(head.getSupvMode());
        dto.setTrspMode(head.getTrspMode());
        dto.setListStat(head.getListStat());
        dto.setInputName(head.getInputName());
        dto.setInputTime(head.getInputTime());
        dto.setRmk(head.getRmk());
        dto.setParam1(head.getParam1());
        if (withChildren) {
            dto.setListItems(toListItemDtos(head.getInvtListTypes()));
        }
        return dto;
    }

    private List<InvtListTypeDto> toListItemDtos(List<InvtListType> list) {
        if (list == null || list.isEmpty()) return Collections.emptyList();
        return list.stream().map(this::toListItemDto).collect(Collectors.toList());
    }

    private InvtListTypeDto toListItemDto(InvtListType item) {
        if (item == null) return null;
        InvtListTypeDto dto = new InvtListTypeDto();
        dto.setId(item.getId());
        dto.setGdsSeqNo(item.getGdsSeqNo());
        dto.setPutrecSeqNo(item.getPutrecSeqNo());
        dto.setGdsMtno(item.getGdsMtno());
        dto.setGdeCd(item.getGdeCd());
        dto.setGdsNm(item.getGdsNm());
        dto.setGdsSpcfModelDesc(item.getGdsSpcfModelDesc());
        dto.setDclUnit(item.getDclUnit());
        dto.setLawfUnit(item.getLawfUnit());
        dto.setSecdLawfUnit(item.getSecdLawfUnit());
        dto.setNat(item.getNat());
        dto.setDclUprcAmt(item.getDclUprcAmt());
        dto.setDclTotalAmt(item.getDclTotalAmt());
        dto.setUsdStatTotalAmt(item.getUsdStatTotalAmt());
        dto.setDclCurr(item.getDclCurr());
        dto.setLawfQty(item.getLawfQty());
        dto.setSecdLawfQty(item.getSecdLawfQty());
        dto.setWtSfVal(item.getWtSfVal());
        dto.setFstSfVal(item.getFstSfVal());
        dto.setSecdSfVal(item.getSecdSfVal());
        dto.setDclQty(item.getDclQty());
        dto.setGrossWt(item.getGrossWt());
        dto.setNetWt(item.getNetWt());
        dto.setLvrylfMode(item.getLvrylfMode());
        dto.setUcnsVerno(item.getUcnsVerno());
        dto.setEntryGdsSeqNo(item.getEntryGdsSeqNo());
        dto.setClyMark(item.getClyMark());
        dto.setApplyTbSeqNo(item.getApplyTbSeqNo());
        dto.setDestinationNat(item.getDestinationNat());
        dto.setModfMark(item.getModfMark());
        dto.setRmk(item.getRmk());
        dto.setParam1(item.getParam1());
        return dto;
    }
}

