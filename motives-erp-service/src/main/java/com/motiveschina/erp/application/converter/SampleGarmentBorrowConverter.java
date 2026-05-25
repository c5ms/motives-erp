package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowDto;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowLineDto;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SampleGarmentBorrowConverter {

    private final SampleGarmentBorrowLineConverter lineConverter;
    private final WarehouseConverter warehouseConverter;
    private final CustomerConverter customerConverter;
    private final FactoryConverter factoryConverter;
    private final SupplierConverter supplierConverter;

    public SampleGarmentBorrowDto toDto(SampleGarmentBorrowOrder entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, SampleGarmentBorrowDto.class,
            SampleGarmentBorrowOrder.Fields.lines,
            SampleGarmentBorrowOrder.Fields.warehouse,
            SampleGarmentBorrowOrder.Fields.customer,
            SampleGarmentBorrowOrder.Fields.factory,
            SampleGarmentBorrowOrder.Fields.supplier);
        dto.setWarehouseId(entity.getWarehouse() != null ? entity.getWarehouse().getId() : null);
        dto.setWarehouse(warehouseConverter.toVo(entity.getWarehouse()));
        dto.setCustomerId(entity.getCustomer() != null ? entity.getCustomer().getId() : null);
        dto.setCustomer(customerConverter.toVo(entity.getCustomer()));
        dto.setFactoryId(entity.getFactory() != null ? entity.getFactory().getId() : null);
        dto.setFactory(factoryConverter.toVo(entity.getFactory()));
        dto.setSupplierId(entity.getSupplier() != null ? entity.getSupplier().getId() : null);
        dto.setSupplier(supplierConverter.toVo(entity.getSupplier()));
        dto.setBorrowQty(entity.getBorrowQty());
        dto.setReturnedQty(entity.getReturnedQty());
        dto.setLostQty(entity.getLostQty());
        dto.setUnreturnedQty(entity.getUnreturnedQty());
        if (entity.getLines() != null) {
            List<SampleGarmentBorrowLineDto> lines = entity.getLines().stream()
                .map(lineConverter::toDto)
                .toList();
            dto.setLines(lines);
        }
        return dto;
    }
}
