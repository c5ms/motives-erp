package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlConsume;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlExg;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHead;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlImg;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class SasNptsEmlConverter {

    private final ModelMapper modelMapper;

    public SasNptsEmlConverter(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public SasNptsEmlHeadDto toDto(SasNptsEmlHead head) {
        return toDto(head, false);
    }

    public SasNptsEmlHeadDto toDetailDto(SasNptsEmlHead head) {
        return toDto(head, true);
    }

    private SasNptsEmlHeadDto toDto(SasNptsEmlHead head, boolean withChildren) {
        if (head == null) return null;
        SasNptsEmlHeadDto dto = new SasNptsEmlHeadDto();
        dto.setId(head.getId());
        dto.setVersion(head.getVersion());
        dto.setCreateAt(head.getCreateAt());
        dto.setUpdateAt(head.getUpdateAt());
        if (head.getFactory() != null) {
            dto.setFactoryId(head.getFactory().getId());
            dto.setFactory(Optional.of(head.getFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
        }
        dto.setStatus(head.getStatus());
        dto.setSeqNo(head.getSeqNo());
        dto.setEmlNo(head.getEmlNo());
        dto.setEmlType(head.getEmlType());
        dto.setEtpsPreentNo(head.getEtpsPreentNo());
        dto.setDclType(head.getDclType());
        dto.setMasterCus(head.getMasterCus());
        dto.setBizopEtpsSccd(head.getBizopEtpsSccd());
        dto.setBizopEtpsno(head.getBizopEtpsno());
        dto.setBizopEtpsNm(head.getBizopEtpsNm());
        dto.setRvsngdEtpsSccd(head.getRvsngdEtpsSccd());
        dto.setRcvgdEtpsno(head.getRcvgdEtpsno());
        dto.setRcvgdEtpsNm(head.getRcvgdEtpsNm());
        dto.setRcvgdEtpsDt(head.getRcvgdEtpsDt());
        dto.setDclEtpsType(head.getDclEtpsType());
        dto.setDclEtpsSccd(head.getDclEtpsSccd());
        dto.setDclEtpsno(head.getDclEtpsno());
        dto.setDclEtpsNm(head.getDclEtpsNm());
        dto.setDclTime(head.getDclTime());
        dto.setSupvMode(head.getSupvMode());
        dto.setApcretNo(head.getApcretNo());
        dto.setImpCtrtNo(head.getImpCtrtNo());
        dto.setExpCtrtNo(head.getExpCtrtNo());
        dto.setValidDate(head.getValidDate());
        dto.setReduNatr(head.getReduNatr());
        dto.setProduceType(head.getProduceType());
        dto.setImpexpPort(head.getImpexpPort());
        dto.setUcnsDclSeg(head.getUcns_dcl_seg());
        dto.setStnderBank(head.getStnderBank());
        dto.setProductRatio(head.getProductRatio());
        dto.setImpCurr(head.getImpCurr());
        dto.setExpCurr(head.getExpCurr());
        dto.setDclTypeMark(head.getDclTypeMark());
        dto.setPauseImpexpMark(head.getPauseImpexpMark());
        dto.setInputEtpsNm(head.getInputEtpsNm());
        dto.setInputEtpsSccd(head.getInputEtpsSccd());
        dto.setInputEtpsTypecd(head.getInputEtpsTypecd());
        dto.setRmk(head.getRmk());
        dto.setInputTime(head.getInputTime());
        dto.setLinkMan(head.getLinkMan());
        dto.setLinkManTel(head.getLinkManTel());
        dto.setCol1(head.getCol1());
        if (withChildren) {
            dto.setSasNptsEmlImgs(toImgDtos(head.getSasNptsEmlImgs()));
            dto.setSasNptsEmlExgs(toExgDtos(head.getSasNptsEmlExgs()));
            dto.setSasNptsEmlConsumes(toConsumeDtos(head.getSasNptsEmlConsumes()));
        }
        return dto;
    }

    private List<SasNptsEmlImgDto> toImgDtos(List<SasNptsEmlImg> list) {
        if (list == null || list.isEmpty()) return Collections.emptyList();
        return list.stream().map(this::toImgDto).collect(Collectors.toList());
    }

    private SasNptsEmlImgDto toImgDto(SasNptsEmlImg img) {
        if (img == null) return null;
        SasNptsEmlImgDto dto = new SasNptsEmlImgDto();
        dto.setId(img.getId());
        dto.setGdsSeqNo(img.getGdsSeqNo());
        dto.setMtpckEndprdType(img.getMtpckEndprdType());
        dto.setGdsMtno(img.getGdsMtno());
        dto.setGdeCd(img.getGdeCd());
        dto.setGdsNm(img.getGdsNm());
        dto.setEndprdGdsSpcfModelDesc(img.getEndprdGdsSpcfModelDesc());
        dto.setDclUnit(img.getDclUnit());
        dto.setLawfUnit(img.getLawfUnit());
        dto.setSecdLawfUnit(img.getSecdLawfUnit());
        dto.setDclQty(img.getDclQty());
        dto.setDclUprcAmt(img.getDclUprcAmt());
        dto.setDclTotalAmt(img.getDclTotalAmt());
        dto.setDclCurr(img.getDclCurr());
        dto.setNatcd(img.getNatcd());
        dto.setLvyrlfMode(img.getLvyrlfMode());
        dto.setAdjmtrMark(img.getAdjmtrMark());
        dto.setGdsAtrcd(img.getGdsAtrcd());
        dto.setModfMark(img.getModfMark());
        dto.setSourceMark(img.getSourceMark());
        dto.setRmk(img.getRmk());
        dto.setImpQty(Objects.isNull(img.getImpQty()) ? BigDecimal.ZERO : img.getImpQty());
        dto.setTheorRemainImpQty(img.getTheorRemainImpQty());
        dto.setExpConsumeQty(Objects.isNull(img.getExpConsumeQty()) ? BigDecimal.ZERO : img.getExpConsumeQty());
        dto.setTheorRemainExpConsumeQty(img.getTheorRemainExpConsumeQty());
        return dto;
    }

    private List<SasNptsEmlExgDto> toExgDtos(List<SasNptsEmlExg> list) {
        if (list == null || list.isEmpty()) return Collections.emptyList();
        return list.stream().map(this::toExgDto).collect(Collectors.toList());
    }

    private SasNptsEmlExgDto toExgDto(SasNptsEmlExg exg) {
        if (exg == null) return null;
        SasNptsEmlExgDto dto = new SasNptsEmlExgDto();
        dto.setId(exg.getId());
        dto.setGdsSeqNo(exg.getGdsSeqNo());
        dto.setMtpckEndprdType(exg.getMtpckEndprdType());
        dto.setGdsMtno(exg.getGdsMtno());
        dto.setGdeCd(exg.getGdeCd());
        dto.setGdsNm(exg.getGdsNm());
        dto.setEndprdGdsSpcfModelDesc(exg.getEndprdGdsSpcfModelDesc());
        dto.setDclUnit(exg.getDclUnit());
        dto.setLawfUnit(exg.getLawfUnit());
        dto.setSecdLawfUnit(exg.getSecdLawfUnit());
        dto.setDclQty(exg.getDclQty());
        dto.setDclUprcAmt(exg.getDclUprcAmt());
        dto.setDclTotalAmt(exg.getDclTotalAmt());
        dto.setDclCurr(exg.getDclCurr());
        dto.setNat(exg.getNat());
        dto.setLvyrlfMode(exg.getLvyrlfMode());
        dto.setGdsAtr(exg.getGdsAtr());
        dto.setModfMark(exg.getModfMark());
        dto.setRmk(exg.getRmk());
        dto.setExpQty(exg.getExpQty());
        dto.setTheorRemainExpQty(exg.getTheorRemainExpQty());
        return dto;
    }

    private List<SasNptsEmlConsumeDto> toConsumeDtos(List<SasNptsEmlConsume> list) {
        if (list == null || list.isEmpty()) return Collections.emptyList();
        return list.stream().map(this::toConsumeDto).collect(Collectors.toList());
    }

    private SasNptsEmlConsumeDto toConsumeDto(SasNptsEmlConsume c) {
        if (c == null) return null;
        SasNptsEmlConsumeDto dto = new SasNptsEmlConsumeDto();
        dto.setId(c.getId());
        dto.setEndprdSeqNo(c.getEndprdSeqNo());
        dto.setEndprdGdsMtno(c.getEndprdGdsMtno());
        dto.setMtpckSeqNo(c.getMtpckSeqNo());
        dto.setMtpckGdsMtno(c.getMtpckGdsMtno());
        dto.setUcnsVerno(c.getUcnsVerno());
        dto.setUcnsQty(c.getUcnsQty());
        dto.setNetUseupQty(c.getNetUseupQty());
        dto.setTgblLossRate(c.getTgblLossRate());
        dto.setIntgbLossRate(c.getIntgbLossRate());
        dto.setUcnsDclStu(c.getUcnsDclStu());
        dto.setModfMark(c.getModfMark());
        dto.setBondMtpckPrpr(c.getBondMtpckPrpr());
        dto.setEtpsExeMark(c.getEtpsExeMark());
        dto.setRmk(c.getRmk());
        dto.setGseqNo(c.getGseqNo());
        dto.setEndprdGdeCd(c.getEndprdGdeCd());
        dto.setEndprdGdsNm(c.getEndprdGdsNm());
        dto.setMtpckGdeCd(c.getMtpckGdeCd());
        dto.setMtpckGdsNm(c.getMtpckGdsNm());
        dto.setMtpckUcnsQty(c.getMtpckUcnsQty());
        return dto;
    }
}
