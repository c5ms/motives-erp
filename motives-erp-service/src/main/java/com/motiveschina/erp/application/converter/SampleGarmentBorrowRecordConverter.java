package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowRecordDto;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrow;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowItem;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowItemRepository;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowRecord;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowRepository;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import com.motiveschina.erp.domain.inventory.stock.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SampleGarmentBorrowRecordConverter {

    private final SampleGarmentBorrowRepository borrowRepository;
    private final SampleGarmentBorrowItemRepository itemRepository;
    private final StockRepository stockRepository;

    public SampleGarmentBorrowRecordDto toDto(SampleGarmentBorrowRecord entity) {
        if (entity == null) return null;

        var dto = new SampleGarmentBorrowRecordDto();
        dto.setId(entity.getId());
        dto.setBorrowId(entity.getBorrowId());
        dto.setBorrowItemId(entity.getBorrowItemId());
        dto.setOperationType(entity.getOperationType());
        dto.setQty(entity.getQty());
        dto.setRemark(entity.getRemark());
        dto.setOperationTime(entity.getOperationTime());
        dto.setOperatorName(entity.getOperatorName());

        var borrow = borrowRepository.findById(entity.getBorrowId()).orElse(null);
        if (borrow != null) {
            dto.setBorrowNo(borrow.getNo());
            dto.setBorrower(borrow.getBorrower());
        }

        var item = itemRepository.findById(entity.getBorrowItemId()).orElse(null);
        if (item != null) {
            var stock = stockRepository.findById(item.getStock().getId()).orElse(null);
            if (stock != null) {
                dto.setStockId(stock.getId());
                dto.setStyleNo(stock.getStyle() != null ? stock.getStyle().getStyleNo() : null);
                dto.setColor(stock.getSampleSpec() != null ? stock.getSampleSpec().getColor() : null);
                dto.setSize(stock.getSampleSpec() != null ? stock.getSampleSpec().getSize() : null);
            }
        }

        return dto;
    }

    public List<SampleGarmentBorrowRecordDto> toDtoList(List<SampleGarmentBorrowRecord> entities) {
        if (entities == null) return new ArrayList<>();
        return entities.stream().map(this::toDto).toList();
    }
}