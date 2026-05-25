package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowLineDto;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowLine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SampleGarmentBorrowLineConverter {

    private final StockConverter stockConverter;

    public SampleGarmentBorrowLineDto toDto(SampleGarmentBorrowLine entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, SampleGarmentBorrowLineDto.class,
            SampleGarmentBorrowLine.Fields.order,
            SampleGarmentBorrowLine.Fields.stock);
        if (entity.getOrder() != null) {
            dto.setOrderId(entity.getOrder().getId());
        }
        if (entity.getStock() != null) {
            dto.setStockId(entity.getStock().getId());
            dto.setStock(stockConverter.toDto(entity.getStock()));
        }
        dto.setUnreturnedQty(entity.getUnreturnedQty());
        return dto;
    }
}
