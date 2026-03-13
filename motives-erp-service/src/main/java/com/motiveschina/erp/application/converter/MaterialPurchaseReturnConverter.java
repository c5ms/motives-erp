package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseReturnDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReturnItemDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.receive.*;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseReturnConverter {

    private final MaterialPurchaseReceiptRepository materialPurchaseReceiptRepository;
    private final MaterialPurchaseReceiptItemRepository materialPurchaseReceiptItemRepository;
    private final SupplierRepository supplierRepository;
    private final MaterialRepository materialRepository;
    private final FactoryRepository factoryRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final ModelMapper modelMapper;

    public MaterialPurchaseReturnDto toDto(MaterialPurchaseReturn materialPurchaseReturn) {
        if (materialPurchaseReturn == null) return null;
        var receipt = materialPurchaseReturn.getReceiptId() != null ? materialPurchaseReceiptRepository.findById(materialPurchaseReturn.getReceiptId()).map(r -> modelMapper.map(r, MaterialPurchaseReceiptVo.class)).orElse(null) : null;
        return new MaterialPurchaseReturnDto()
            .setId(materialPurchaseReturn.getId())
            .setVersion(materialPurchaseReturn.getVersion())
            .setSupplierId(materialPurchaseReturn.getSupplier() != null ? materialPurchaseReturn.getSupplier().getId() : null)
            .setSupplier(Optional.ofNullable(materialPurchaseReturn.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setMaterialCategory(materialPurchaseReturn.getMaterialCategory())
            .setNo(materialPurchaseReturn.getNo())
            .setReturnDate(materialPurchaseReturn.getReturnDate())
            .setReason(materialPurchaseReturn.getReason())
            .setRemark(materialPurchaseReturn.getRemark())
            .setReceiptId(materialPurchaseReturn.getReceiptId())
            .setReceipt(receipt)
            .setStatus(materialPurchaseReturn.getStatus())
            .setItems(toItemDtos(materialPurchaseReturn.getItems()))
            .setCreateAt(materialPurchaseReturn.getCreateAt())
            .setUpdateAt(materialPurchaseReturn.getUpdateAt())
            ;
    }

    private List<MaterialPurchaseReturnItemDto> toItemDtos(List<MaterialPurchaseReturnItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }


    public MaterialPurchaseReturnItemDto toReturnableItemDto(MaterialPurchaseReceiptItem receiptItem) {
        if (receiptItem == null) return null;
        var receiveQty = receiptItem.getReceiveQty() != null ? receiptItem.getReceiveQty() : BigDecimal.ZERO;
        var returnedQty = receiptItem.getReturnedQty() != null ? receiptItem.getReturnedQty() : BigDecimal.ZERO;
        return buildReturnItemDto(receiptItem.getMaterial() != null ? receiptItem.getMaterial().getId() : null,
            receiptItem.getSupplier() != null ? receiptItem.getSupplier().getId() : null,
            receiptItem.getReceiveFactory() != null ? receiptItem.getReceiveFactory().getId() : null,
            receiptItem.getBulkOrderId(), receiptItem.getPurchaseId(), receiveQty, returnedQty, null)
            .setReceiptItemId(receiptItem.getId()).setPurchaseId(receiptItem.getPurchaseId()).setBulkMaterialId(receiptItem.getBulkMaterialId());
    }

    public MaterialPurchaseReturnItemDto toItemDto(MaterialPurchaseReturnItem item) {
        if (item == null) return null;
        var receiptItem = materialPurchaseReceiptItemRepository.findById(item.getReceiptItemId()).orElse(null);
        var receiveQty = receiptItem != null && receiptItem.getReceiveQty() != null ? receiptItem.getReceiveQty() : BigDecimal.ZERO;
        var returnedQty = receiptItem != null && receiptItem.getReturnedQty() != null ? receiptItem.getReturnedQty() : BigDecimal.ZERO;
        return buildReturnItemDto(item.getMaterial() != null ? item.getMaterial().getId() : null,
            item.getSupplier() != null ? item.getSupplier().getId() : null,
            item.getReceiveFactory() != null ? item.getReceiveFactory().getId() : null,
            item.getBulkOrderId(), item.getPurchaseId(), receiveQty, returnedQty, item.getReturnQty())
            .setId(item.getId()).setVersion(item.getVersion()).setReceiptItemId(item.getReceiptItemId()).setPurchaseId(item.getPurchaseId()).setBulkMaterialId(item.getBulkMaterialId());
    }

    private MaterialPurchaseReturnItemDto buildReturnItemDto(Long materialId, Long supplierId, Long receiveFactoryId, Long bulkOrderId, Long purchaseId, BigDecimal receiveQty, BigDecimal returnedQty, BigDecimal returnQty) {
        return new MaterialPurchaseReturnItemDto()
            .setMaterialId(materialId)
            .setMaterial(Optional.ofNullable(materialId).flatMap(materialRepository::findById).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setSupplierId(supplierId)
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setReceiveFactoryId(receiveFactoryId)
            .setReceiveFactory(Optional.ofNullable(receiveFactoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setReceiveQty(receiveQty)
            .setReturnedQty(returnedQty)
            .setReturnableQty(receiveQty.subtract(returnedQty))
            .setReturnQty(returnQty)
            .setBulkOrderId(bulkOrderId)
            .setBulkOrder(Optional.ofNullable(bulkOrderId).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setPurchaseSchedule(Optional.ofNullable(purchaseId).flatMap(materialPurchaseScheduleRepository::findById).map(p -> modelMapper.map(p, MaterialPurchaseScheduleVo.class)).orElse(null))
            .setPurchaseOrderId(Optional.ofNullable(purchaseId).flatMap(materialPurchaseScheduleRepository::findById).map(MaterialPurchaseSchedule::getPurchaseOrderId).orElse(null))
            .setPurchaseOrder(Optional.ofNullable(purchaseId).flatMap(materialPurchaseScheduleRepository::findById)
                .flatMap(p -> Optional.ofNullable(p.getPurchaseOrderId()))
                .flatMap(materialPurchaseOrderRepository::findById)
                .map(o -> modelMapper.map(o, MaterialPurchaseOrderVo.class)).orElse(null));
    }
}
