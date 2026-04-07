package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.StockDto;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import org.springframework.stereotype.Component;

@Component
public class StockConverter {

    public StockDto toDto(Stock stock) {
        if (stock == null) return null;
        var dto = BeanUtil.copyProperties(stock, StockDto.class);
        if (stock.getQuantity() != null) {
            dto.setTotalQty(stock.getQuantity().getTotalQty());
            dto.setAvailableQty(stock.getQuantity().getAvailableQty());
            dto.setLockedQty(stock.getQuantity().getLockedQty());
        }
        return dto;
    }
}
