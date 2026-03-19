package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseReceiptConverter {

    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final ModelMapper modelMapper;

    public MaterialPurchaseReceiptDto toDto(MaterialPurchaseReceipt receipt) {
        if (receipt == null) return null;
        var contractVo = receipt.getContractId() != null ? materialPurchaseContractRepository.findById(receipt.getContractId())
            .map(c -> {
                var vo = modelMapper.map(c, MaterialPurchaseContractVo.class);
                vo.setTotalAmountWithTax(c.getAmount().getTotalAmountWithTax());
                return vo;
            }).orElse(null) : null;
        return new MaterialPurchaseReceiptDto()
            .setId(receipt.getId())
            .setVersion(receipt.getVersion())
            .setSupplierId(receipt.getSupplier() != null ? receipt.getSupplier().getId() : null)
            .setSupplier(Optional.ofNullable(receipt.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setMaterialCategory(receipt.getMaterialCategory())
            .setNo(receipt.getNo())
            .setReceiveDate(receipt.getReceiveDate())
            .setReceiver(receipt.getReceiver())
            .setRemark(receipt.getRemark())
            .setContractId(receipt.getContractId())
            .setContractNo(contractVo != null && contractVo.getNo() != null ? contractVo.getNo() : null)
            .setContract(contractVo)
            .setStatus(receipt.getStatus())
            .setItems(toItemDtos(receipt.getItems()))
            .setCreateAt(receipt.getCreateAt())
            .setUpdateAt(receipt.getUpdateAt());
    }

    private List<MaterialPurchaseReceiptItemDto> toItemDtos(List<MaterialPurchaseReceiptItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public MaterialPurchaseReceiptItemDto toItemDto(MaterialPurchaseReceiptItem item) {
        if (item == null) return null;
        return new MaterialPurchaseReceiptItemDto()
            .setId(item.getId())
            .setVersion(item.getVersion())
            .setPurchaseId(item.getPurchaseId())
            .setMaterialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .setMaterial(Optional.ofNullable(item.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setSupplierId(item.getSupplier() != null ? item.getSupplier().getId() : null)
            .setSupplier(Optional.ofNullable(item.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setReceiveFactoryId(item.getReceiveFactory() != null ? item.getReceiveFactory().getId() : null)
            .setReceiveFactory(Optional.ofNullable(item.getReceiveFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setReceiveQty(item.getReceiveQty())
            .setBookQty(item.getBookQty())
            .setPostedQty(item.getPostedQty())
            .setContractUnitPrice(item.getContractUnitPrice())
            .setCostPrice(item.getCostPrice())
            .setReturnedQty(item.getReturnedQty())
            .setBulkOrderId(item.getBulkOrderId())
            .setBulkOrder(Optional.ofNullable(item.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setBulkMaterialId(item.getBulkMaterialId())
            .setRemark(item.getRemark())
            .setIsFinal(item.isFinal())
            .setPurchaseSchedule(Optional.ofNullable(item.getPurchaseId()).flatMap(materialPurchaseScheduleRepository::findById).map(p -> modelMapper.map(p, MaterialPurchaseScheduleVo.class)).orElse(null))
            .setPurchaseOrderId(item.getPurchaseOrderId())
            .setPurchaseOrder(Optional.ofNullable(item.getPurchaseOrderId()).flatMap(materialPurchaseOrderRepository::findById).map(o -> modelMapper.map(o, MaterialPurchaseOrderVo.class)).orElse(null));
    }
}
