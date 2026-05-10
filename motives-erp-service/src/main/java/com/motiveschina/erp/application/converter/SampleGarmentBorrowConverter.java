package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowDto;
import com.motiveschina.erp.application.model.vo.WarehouseVo;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SampleGarmentBorrowConverter {

    private final SampleGarmentBorrowItemConverter itemConverter;
    private final CustomerConverter customerConverter;
    private final FactoryConverter factoryConverter;
    private final SupplierConverter supplierConverter;
    private final WarehouseConverter warehouseConverter;

    public SampleGarmentBorrowDto toDto(SampleGarmentBorrow entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, SampleGarmentBorrowDto.class,
            SampleGarmentBorrow.Fields.items,
            SampleGarmentBorrow.Fields.customer,
            SampleGarmentBorrow.Fields.factory,
            SampleGarmentBorrow.Fields.supplier,
            SampleGarmentBorrow.Fields.warehouse);
        
        dto.setWarehouseId(entity.getWarehouse() != null ? entity.getWarehouse().getId() : null);
        dto.setWarehouse(warehouseConverter.toVo(entity.getWarehouse()));
        
        dto.setCustomer(customerConverter.toVo(entity.getCustomer()));
        dto.setFactory(factoryConverter.toVo(entity.getFactory()));
        dto.setSupplier(supplierConverter.toVo(entity.getSupplier()));
        
        dto.setBorrowQty(BigDecimal.valueOf(entity.getBorrowQty()));
        dto.setReturnedQty(BigDecimal.valueOf(entity.getReturnedQty()));
        dto.setLostQty(BigDecimal.valueOf(entity.getLostQty()));
        
        if (entity.getCustomer() != null) {
            dto.setCustomerId(entity.getCustomer().getId());
        }
        if (entity.getFactory() != null) {
            dto.setFactoryId(entity.getFactory().getId());
        }
        if (entity.getSupplier() != null) {
            dto.setSupplierId(entity.getSupplier().getId());
        }
        
        dto.setItems(entity.getItems() != null ?
            entity.getItems().stream().map(itemConverter::toDto).collect(Collectors.toList()) :
            null);
        return dto;
    }
}