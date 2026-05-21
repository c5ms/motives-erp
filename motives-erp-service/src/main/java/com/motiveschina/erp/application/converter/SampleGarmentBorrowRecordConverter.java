package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowRecordDto;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowRecord;
import org.springframework.stereotype.Component;

@Component
public class SampleGarmentBorrowRecordConverter {

    public SampleGarmentBorrowRecordDto toDto(SampleGarmentBorrowRecord entity) {
        if (entity == null) return null;
        return BeanUtil.copyProperties(entity, SampleGarmentBorrowRecordDto.class);
    }
}
