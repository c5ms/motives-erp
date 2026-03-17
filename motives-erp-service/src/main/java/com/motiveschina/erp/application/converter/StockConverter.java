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
        var dto = new StockDto();
        dto.setId(stock.getId());
        dto.setStatus(stock.getStatus());
        dto.setStockType(stock.getStockType());
        dto.setUnitPrice(stock.getUnitPrice());
        dto.setTotalValue(stock.getTotalValue());
        dto.setShared(stock.getShared());
        dto.setLocked(stock.getLocked());
        dto.setStockInTime(stock.getStockInTime());
        dto.setStockOutTime(stock.getStockOutTime());
        if (stock.getQuantity() != null) {
            dto.setTotalQty(stock.getQuantity().getTotalQty());
            dto.setAvailableQty(stock.getQuantity().getAvailableQty());
            dto.setLockedQty(stock.getQuantity().getLockedQty());
        }
        dto.setMaterial(stock.getMaterial() != null ? modelMapper.map(stock.getMaterial(), MaterialVo.class) : null);
        dto.setSupplier(stock.getSupplier() != null ? modelMapper.map(stock.getSupplier(), SupplierVo.class) : null);
        dto.setCustomer(stock.getCustomer() != null ? modelMapper.map(stock.getCustomer(), CustomerVo.class) : null);
        dto.setFactory(stock.getFactory() != null ? modelMapper.map(stock.getFactory(), FactoryVo.class) : null);
        dto.setBulkOrder(stock.getBulkOrder() != null ? modelMapper.map(stock.getBulkOrder(), BulkOrderVo.class) : null);
        dto.setMaterialPurchaseOrder(stock.getMaterialPurchaseOrder() != null ? modelMapper.map(stock.getMaterialPurchaseOrder(), MaterialPurchaseOrderVo.class) : null);
        dto.setStyle(stock.getStyle() != null ? modelMapper.map(stock.getStyle(), StyleVo.class) : null);
        dto.setSampleOrder(stock.getSampleOrder() != null ? modelMapper.map(stock.getSampleOrder(), SampleOrderVo.class) : null);
        return dto;
    }
}
