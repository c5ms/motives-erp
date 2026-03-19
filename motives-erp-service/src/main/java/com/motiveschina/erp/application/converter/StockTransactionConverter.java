package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.StockTransactionDto;
import com.motiveschina.erp.domain.inventory.transaction.StockTransaction;
import org.springframework.stereotype.Component;

@Component
public class StockTransactionConverter {

    public StockTransactionDto toDto(StockTransaction tx) {
        if (tx == null) return null;
        var dto = new StockTransactionDto();
        dto.setId(tx.getId());
        dto.setDirection(tx.getDirection());
        dto.setOperation(tx.getBiz());
        dto.setChangeQty(tx.getChangeQty());
        dto.setTransactionTime(tx.getTransactionTime());
        dto.setBusinessDate(tx.getBusinessDate());
        return dto;
    }
}
