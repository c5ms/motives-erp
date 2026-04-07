package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.BulkQuotationDto;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
import org.springframework.stereotype.Component;

@Component
public class BulkQuotationConverter {

    public BulkQuotationDto toDto(BulkQuotation entity) {
        return entity == null ? null : BeanUtil.copyProperties(entity, BulkQuotationDto.class);
    }
}
