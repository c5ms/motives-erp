package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleOrderReceiptDto;
import com.motiveschina.erp.domain.develop.receive.SampleOrderReceipt;
import org.springframework.stereotype.Component;

@Component
public class SampleOrderReceiptConverter {

    public SampleOrderReceiptDto toDto(SampleOrderReceipt receipt) {
        if (receipt == null) return null;
        var dto = BeanUtil.copyProperties(receipt, SampleOrderReceiptDto.class);
        dto.setSampleOrderId(receipt.getSampleOrder() != null ? receipt.getSampleOrder().getId() : null);
        return dto;
    }
}
