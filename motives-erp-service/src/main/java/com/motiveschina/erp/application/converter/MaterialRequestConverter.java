package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestItemDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.material.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItemRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestItem;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialRequestConverter {
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkOrderItemRepository bulkOrderItemRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final ModelMapper modelMapper;

    public MaterialRequestDto toDto(MaterialRequest plan) {
        if (plan == null) return null;
        var qty = plan.getQuantity();
        return modelMapper.map(plan, MaterialRequestDto.class)
            .setMaterial(Optional.ofNullable(plan.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setSupplier(Optional.ofNullable(plan.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setDemandQty(qty.getDemandQty())
            .setPurchaseQty(qty.getPurchaseQty())
            .setTransferQty(qty.getTransferQty())
            .setPendingQty(qty.getPendingQty())
            .setBulkMaterial(Optional.ofNullable(plan.getBulkMaterialId()).flatMap(bulkMaterialRepository::findById).map(m -> modelMapper.map(m, BulkMaterialVo.class)).orElse(null))
            .setCustomer(Optional.ofNullable(plan.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrder(Optional.ofNullable(plan.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setPurchaseOrder(Optional.ofNullable(plan.getPurchaseOrderId()).flatMap(materialPurchaseOrderRepository::findById).map(o -> modelMapper.map(o, MaterialPurchaseOrderVo.class)).orElse(null))
            .setItems(toItemDtos(plan.getItems()));
    }


    private List<MaterialRequestItemDto> toItemDtos(List<MaterialRequestItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public MaterialRequestItemDto toItemDto(MaterialRequestItem item) {
        if (item == null) {
            return null;
        }
        return modelMapper.map(item, MaterialRequestItemDto.class)
            .setBulkOrderItem(Optional.ofNullable(item.getBulkOrderItemId()).flatMap(bulkOrderItemRepository::findById).map(o -> modelMapper.map(o, BulkOrderItemVo.class)).orElse(null))
            .setPlanId(item.getPlan() != null ? item.getPlan().getId() : null)
            .setCustomerId(item.getCustomer() != null ? item.getCustomer().getId() : null);
    }

}
