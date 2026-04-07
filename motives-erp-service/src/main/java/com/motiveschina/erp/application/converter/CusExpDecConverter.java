package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CusExpDecDto;
import com.motiveschina.erp.application.model.dto.CusExpDecFeeDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.customs.export.CusExpDec;
import com.motiveschina.erp.domain.customs.export.CusExpDecFee;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CusExpDecConverter {

    private final ModelMapper modelMapper;

    public CusExpDecDto toDto(CusExpDec dec) {
        if (dec == null) return null;
        var dto = new CusExpDecDto();
        dto.setId(dec.getId());
        dto.setVersion(dec.getVersion());
        dto.setNo(dec.getNo());
        dto.setCompanyId(dec.getCompany() != null ? dec.getCompany().getId() : null);
        dto.setCompanyVo(Optional.ofNullable(dec.getCompany()).map(c -> modelMapper.map(c, CompanyVo.class)).orElse(null));
        dto.setInvoiceNos(dec.getInvoiceNos());
        dto.setCurrency(dec.getCurrency());
        dto.setExchangeRate(dec.getExchangeRate());
        dto.setTotalAmount(dec.getTotalAmount());
        dto.setRemark(dec.getRemark());
        dto.setTotalQuantity(dec.getTotalQuantity());
        dto.setTotalGrossWeight(dec.getTotalGrossWeight());
        dto.setTotalNetWeight(dec.getTotalNetWeight());
        dto.setTotalBoxes(dec.getTotalBoxes());
        dto.setTotalValue(dec.getTotalValue());
        dto.setFees(toFeeDtos(dec.getFees()));
        dto.setStatus(dec.getStatus());
        dto.setCreateAt(dec.getCreateAt());
        dto.setUpdateAt(dec.getUpdateAt());
        dto.setPackingListFileId(dec.getPackingListFile() != null ? dec.getPackingListFile().getId() : null);
        dto.setPackingListFile(Optional.ofNullable(dec.getPackingListFile()).map(f -> modelMapper.map(f, SysFileVo.class)).orElse(null));
        dto.setInvoiceFileId(dec.getInvoiceFile() != null ? dec.getInvoiceFile().getId() : null);
        dto.setInvoiceFile(Optional.ofNullable(dec.getInvoiceFile()).map(f -> modelMapper.map(f, SysFileVo.class)).orElse(null));
        dto.setContractFileId(dec.getContractFile() != null ? dec.getContractFile().getId() : null);
        dto.setContractFile(Optional.ofNullable(dec.getContractFile()).map(f -> modelMapper.map(f, SysFileVo.class)).orElse(null));
        dto.setCustomsFormFileId(dec.getCustomsFormFile() != null ? dec.getCustomsFormFile().getId() : null);
        dto.setCustomsFormFile(Optional.ofNullable(dec.getCustomsFormFile()).map(f -> modelMapper.map(f, SysFileVo.class)).orElse(null));
        return dto;
    }

    private List<CusExpDecFeeDto> toFeeDtos(List<CusExpDecFee> fees) {
        if (fees == null || fees.isEmpty()) return Collections.emptyList();
        return fees.stream().map(this::toFeeDto).toList();
    }

    public CusExpDecFeeDto toFeeDto(CusExpDecFee fee) {
        if (fee == null) return null;
        var dto = new CusExpDecFeeDto();
        dto.setId(fee.getId());
        dto.setVersion(fee.getVersion());
        dto.setCusExpDecId(fee.getCusExpDec() != null ? fee.getCusExpDec().getId() : null);
        dto.setFeeType(fee.getFeeType());
        dto.setExpectedAmount(fee.getExpectedAmount());
        dto.setActualAmount(fee.getActualAmount());
        dto.setRemark(fee.getRemark());
        dto.setCreateAt(fee.getCreateAt());
        dto.setUpdateAt(fee.getUpdateAt());
        return dto;
    }
}
