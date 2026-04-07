package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialTransferDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialTransferConverter {

    private final BulkOrderRepository bulkOrderRepository;

    public MaterialTransferDto toDto(MaterialTransferSchedule transfer) {
        if (transfer == null) return null;
        var dto = BeanUtil.copyProperties(transfer, MaterialTransferDto.class);
        dto.setRequestId(transfer.getRequest() != null ? transfer.getRequest().getId() : null);
        dto.setMaterialId(transfer.getMaterial() != null ? transfer.getMaterial().getId() : null);
        dto.setSupplierId(transfer.getSupplier() != null ? transfer.getSupplier().getId() : null);
        dto.setCustomerId(transfer.getCustomer() != null ? transfer.getCustomer().getId() : null);
        dto.setMaterial(Optional.ofNullable(transfer.getMaterial()).map(m -> BeanUtil.copyProperties(m, MaterialVo.class)).orElse(null));
        dto.setSupplier(Optional.ofNullable(transfer.getSupplier()).map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
        dto.setCustomer(Optional.ofNullable(transfer.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setBulkOrder(Optional.ofNullable(transfer.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> BeanUtil.copyProperties(o, BulkOrderVo.class)).orElse(null));
        dto.setStyleId(transfer.getStyle() != null ? transfer.getStyle().getId() : null);
        dto.setStyle(Optional.ofNullable(transfer.getStyle()).map(s -> BeanUtil.copyProperties(s, StyleVo.class)).orElse(null));
        dto.setOriginalFactoryId(transfer.getOriginalFactory() != null ? transfer.getOriginalFactory().getId() : null);
        dto.setOriginalFactory(Optional.ofNullable(transfer.getOriginalFactory()).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setReceiveFactoryId(transfer.getReceiveFactory() != null ? transfer.getReceiveFactory().getId() : null);
        dto.setReceiveFactory(Optional.ofNullable(transfer.getReceiveFactory()).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        return dto;
    }
}
