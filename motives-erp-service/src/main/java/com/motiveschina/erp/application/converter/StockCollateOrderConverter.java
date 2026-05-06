package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.StockCollateOrderDto;
import com.motiveschina.erp.application.model.dto.StockCollateOrderItemDto;
import com.motiveschina.erp.application.model.dto.StockDto;
import com.motiveschina.erp.domain.inventory.collate.StockCollateOrder;
import com.motiveschina.erp.domain.inventory.collate.StockCollateOrderItem;
import com.motiveschina.erp.domain.inventory.collate.StockCollateOrderRepository;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import com.motiveschina.erp.domain.inventory.stock.StockRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockCollateOrderConverter {

    private final StockCollateOrderRepository stockCollateOrderRepository;
    private final StockRepository stockRepository;
    private final ModelMapper modelMapper;

    public Optional<StockCollateOrderDto> toDto(Long id) {
        if (id == null) return Optional.empty();
        return stockCollateOrderRepository.findById(id).map(this::toDto);
    }

    public StockCollateOrderDto toDto(StockCollateOrder order) {
        if (order == null) return null;
        return new StockCollateOrderDto()
            .setId(order.getId())
            .setNo(order.getNo() != null ? order.getNo().toString() : null)
            .setPlanStartDate(order.getPlanStartDate())
            .setPlanEndDate(order.getPlanEndDate())
            .setActualEndDate(order.getActualEndDate())
            .setStatus(order.getStatus())
            .setRemark(order.getRemark())
            .setItems(toBatchDtos(order.getItems()))
            .setCreateAt(order.getCreateAt())
            .setUpdateAt(order.getUpdateAt())
            ;
    }

    private List<StockCollateOrderItemDto> toBatchDtos(List<StockCollateOrderItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toBatchDto).toList();
    }

    public StockCollateOrderItemDto toBatchDto(StockCollateOrderItem item) {
        if (item == null) return null;
        StockDto stock = item.getStockId() != null
            ? stockRepository.findById(item.getStockId()).map(this::toStockDto).orElse(null)
            : null;
        return new StockCollateOrderItemDto()
            .setId(item.getId())
            .setStockId(item.getStockId())
            .setStock(stock)
            .setQuantity(item.getQuantity())
            ;
    }

    private StockDto toStockDto(Stock stock) {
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
