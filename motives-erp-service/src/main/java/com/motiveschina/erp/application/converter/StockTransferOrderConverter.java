package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.StockTransferOrderDto;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrder;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StockTransferOrderConverter {

    private final ModelMapper modelMapper;

    public StockTransferOrderDto toDto(StockTransferOrder order) {
        if (order == null) return null;
        var dto = modelMapper.map(order, StockTransferOrderDto.class);
        dto.setOriginalFactoryId(Optional.ofNullable(order.getOriginalFactory()).map(f -> f.getId()).orElse(null));
        dto.setOriginalFactory(Optional.ofNullable(order.getOriginalFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
        dto.setReceiveFactoryId(Optional.ofNullable(order.getReceiveFactory()).map(f -> f.getId()).orElse(null));
        dto.setReceiveFactory(Optional.ofNullable(order.getReceiveFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
        return dto;
    }
}
