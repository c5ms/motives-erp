package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.StockDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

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
        dto.setCustomer(Optional.ofNullable(stock.getCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class))
            .orElse(null));
        dto.setWarehouse(Optional.ofNullable(stock.getWarehouse())
            .map(w -> BeanUtil.copyProperties(w, WarehouseVo.class))
            .orElse(null));
        if (stock.getSampleGarmentInboundLine() != null && stock.getSampleGarmentInboundLine().getOrder() != null) {
            dto.setInboundId(stock.getSampleGarmentInboundLine().getOrder().getId());
            dto.setInboundNo(stock.getSampleGarmentInboundLine().getOrder().getNo() != null ? stock.getSampleGarmentInboundLine().getOrder().getNo().toString() : null);
        }
        if (stock.getSampleSpec() != null) {
            dto.setColor(stock.getSampleSpec().getColor());
            dto.setSize(stock.getSampleSpec().getSize());
            dto.setComposition(stock.getSampleSpec().getComposition());
            dto.setSampleGarmentSource(stock.getSampleSpec().getSampleGarmentSource());
        }
        dto.setLocationRemark(stock.getLocationRemark());
        dto.setStyle(Optional.ofNullable(stock.getStyle())
            .map(s -> BeanUtil.copyProperties(s, StyleVo.class))
            .orElse(null));
        return dto;
    }
}
