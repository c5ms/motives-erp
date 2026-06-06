package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowRecordDto;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowLine;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowLineRepository;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowRecord;
import com.motiveschina.erp.domain.sys.style.Style;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SampleGarmentBorrowRecordConverter {

    private final SampleGarmentBorrowLineRepository lineRepository;

    public SampleGarmentBorrowRecordDto toDto(SampleGarmentBorrowRecord entity) {
        if (entity == null) return null;
        SampleGarmentBorrowRecordDto dto = BeanUtil.copyProperties(entity, SampleGarmentBorrowRecordDto.class);

        SampleGarmentBorrowLine line = lineRepository.findById(entity.getBorrowLineId()).orElse(null);
        if (line != null && line.getStock() != null) {
            Stock stock = line.getStock();
            dto.setStockId(stock.getId());
            dto.setColor(stock.getSampleSpec() != null ? stock.getSampleSpec().getColor() : null);
            dto.setSize(stock.getSampleSpec() != null ? stock.getSampleSpec().getSize() : null);
            Style style = stock.getStyle();
            dto.setBulkStyleNo(style != null ? style.getBulkStyleNo() : null);
        }

        return dto;
    }
}
