package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SampleOrderReceiptDto;
import com.motiveschina.erp.domain.develop.receive.SampleOrderReceipt;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor

public class SampleOrderReceiptConverter {

    private final ModelMapper modelMapper;

    public SampleOrderReceiptDto toDto(SampleOrderReceipt receipt) {
        if (receipt == null) return null;
        var dto = modelMapper.map(receipt, SampleOrderReceiptDto.class);
        dto.setSampleOrderId(receipt.getSampleOrder() != null ? receipt.getSampleOrder().getId() : null);
        return dto;
    }
}
