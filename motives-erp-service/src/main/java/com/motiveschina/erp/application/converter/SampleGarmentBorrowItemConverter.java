package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowItemDto;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SampleGarmentBorrowItemConverter {

    private final StockConverter stockConverter;

    public SampleGarmentBorrowItemDto toDto(SampleGarmentBorrowItem entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, SampleGarmentBorrowItemDto.class,
            SampleGarmentBorrowItem.Fields.stock,
            SampleGarmentBorrowItem.Fields.borrow);
        dto.setStockId(entity.getStock() != null ? entity.getStock().getId() : null);
        dto.setBorrowId(entity.getBorrow() != null ? entity.getBorrow().getId() : null);
        if (entity.getStock() != null) {
            dto.setStock(stockConverter.toDto(entity.getStock()));
        }
        return dto;
    }
}