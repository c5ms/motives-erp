package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.StockTransferOrderDto;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class StockTransferOrderConverter {

    public StockTransferOrderDto toDto(StockTransferOrder order) {
        if (order == null) return null;
        var dto = BeanUtil.copyProperties(order, StockTransferOrderDto.class);
        dto.setOriginalFactoryId(Optional.ofNullable(order.getOriginalFactory()).map(f -> f.getId()).orElse(null));
        dto.setOriginalFactory(Optional.ofNullable(order.getOriginalFactory()).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setReceiveFactoryId(Optional.ofNullable(order.getReceiveFactory()).map(f -> f.getId()).orElse(null));
        dto.setReceiveFactory(Optional.ofNullable(order.getReceiveFactory()).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        return dto;
    }
}
