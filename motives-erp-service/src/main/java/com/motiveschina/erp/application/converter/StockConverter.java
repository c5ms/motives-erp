package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.StockDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StockConverter {

    private final ModelMapper modelMapper;

    public StockDto toDto(Stock stock) {
        if (stock == null) return null;
        var dto = modelMapper.map(stock, StockDto.class);
        if (stock.getQuantity() != null) {
            dto.setTotalQty(stock.getQuantity().getTotalQty());
            dto.setAvailableQty(stock.getQuantity().getAvailableQty());
            dto.setLockedQty(stock.getQuantity().getLockedQty());
        }
        return dto;
    }
}
