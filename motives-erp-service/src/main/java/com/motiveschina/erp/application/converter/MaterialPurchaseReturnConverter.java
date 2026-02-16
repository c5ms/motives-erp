package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseReturnDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReturnItemDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseReceiptVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturn;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseReturnConverter {

    private final MaterialPurchaseReturnRepository materialPurchaseReturnRepository;
    private final MaterialPurchaseReceiptRepository materialPurchaseReceiptRepository;
    private final MaterialPurchaseReceiptItemRepository materialPurchaseReceiptItemRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final SupplierRepository supplierRepository;
    private final MaterialRepository materialRepository;
    private final FactoryRepository factoryRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final ModelMapper modelMapper;

    public MaterialPurchaseReturnDto toDto(MaterialPurchaseReturn materialPurchaseReturn) {
        if (materialPurchaseReturn == null) return null;
        var supplierId = materialPurchaseReturn.getSupplier() != null ? materialPurchaseReturn.getSupplier().getId() : null;
        var receipt = materialPurchaseReturn.getReceiptId() != null ? materialPurchaseReceiptRepository.findById(materialPurchaseReturn.getReceiptId()).map(this::toReceiptVo).orElse(null) : null;
        return new MaterialPurchaseReturnDto()
            .setId(materialPurchaseReturn.getId())
            .setVersion(materialPurchaseReturn.getVersion())
            .setSupplierId(supplierId)
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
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
            .setUpdateAt(materialPurchaseReturn.getUpdateAt());
    }

    private List<MaterialPurchaseReturnItemDto> toItemDtos(List<MaterialPurchaseReturnItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    private MaterialPurchaseReceiptVo toReceiptVo(MaterialPurchaseReceipt receipt) {
        if (receipt == null) return null;
        var contractNo = receipt.getContractId() != null ? materialPurchaseContractRepository.findById(receipt.getContractId()).map(c -> c.getNo() != null ? c.getNo().toString() : null).orElse(null) : null;
        return MaterialPurchaseReceiptVo.builder().id(receipt.getId()).no(receipt.getNo()).receiveDate(receipt.getReceiveDate()).status(receipt.getStatus()).contractNo(contractNo).build();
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
            .setPurchase(Optional.ofNullable(purchaseId).flatMap(materialPurchaseRepository::findById).map(p -> modelMapper.map(p, MaterialPurchaseVo.class)).orElse(null));
    }
}
