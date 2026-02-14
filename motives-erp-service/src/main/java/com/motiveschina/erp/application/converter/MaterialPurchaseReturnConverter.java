package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReturnDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReturnItemDto;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturn;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseReturnConverter {

    private final MaterialPurchaseReturnRepository materialPurchaseReturnRepository;
    private final MaterialPurchaseReceiptRepository materialPurchaseReceiptRepository;
    private final MaterialPurchaseReceiptItemRepository materialPurchaseReceiptItemRepository;

    public Optional<MaterialPurchaseReturnDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseReturnRepository.findByIdWithItems(id).map(this::toDto);
    }

    public MaterialPurchaseReturnDto toDto(MaterialPurchaseReturn materialPurchaseReturn) {
        if (materialPurchaseReturn == null) {
            return null;
        }
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var receiptConverter = SpringUtil.getBean(MaterialPurchaseReceiptConverter.class);
        var receipt = materialPurchaseReturn.getReceiptId() != null
            ? materialPurchaseReceiptRepository.findById(materialPurchaseReturn.getReceiptId()).map(receiptConverter::toVo).orElse(null)
            : null;
        return MaterialPurchaseReturnDto.builder()
            .id(materialPurchaseReturn.getId())
            .version(materialPurchaseReturn.getVersion())
            .supplierId(materialPurchaseReturn.getSupplier() != null ? materialPurchaseReturn.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(materialPurchaseReturn.getSupplier() != null ? materialPurchaseReturn.getSupplier().getId() : null).orElse(null))
            .materialCategory(materialPurchaseReturn.getMaterialCategory())
            .no(materialPurchaseReturn.getNo())
            .returnDate(materialPurchaseReturn.getReturnDate())
            .reason(materialPurchaseReturn.getReason())
            .remark(materialPurchaseReturn.getRemark())
            .receiptId(materialPurchaseReturn.getReceiptId())
            .receipt(receipt)
            .status(materialPurchaseReturn.getStatus())
            .items(toItemDtos(materialPurchaseReturn.getItems()))
            .createAt(materialPurchaseReturn.getCreateAt())
            .updateAt(materialPurchaseReturn.getUpdateAt())
            .build();
    }

    private List<MaterialPurchaseReturnItemDto> toItemDtos(List<MaterialPurchaseReturnItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public MaterialPurchaseReturnItemDto toReturnableItemDto(MaterialPurchaseReceiptItem receiptItem) {
        if (receiptItem == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var materialPurchaseConverter = SpringUtil.getBean(MaterialPurchaseConverter.class);
        var receiveQty = receiptItem.getReceiveQty() != null ? receiptItem.getReceiveQty() : BigDecimal.ZERO;
        var returnedQty = receiptItem.getReturnedQty() != null ? receiptItem.getReturnedQty() : BigDecimal.ZERO;
        return MaterialPurchaseReturnItemDto.builder()
            .receiptItemId(receiptItem.getId())
            .purchaseId(receiptItem.getPurchaseId())
            .materialId(receiptItem.getMaterial() != null ? receiptItem.getMaterial().getId() : null)
            .material(materialConverter.toVo(receiptItem.getMaterial() != null ? receiptItem.getMaterial().getId() : null).orElse(null))
            .supplierId(receiptItem.getSupplier() != null ? receiptItem.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(receiptItem.getSupplier() != null ? receiptItem.getSupplier().getId() : null).orElse(null))
            .receiveFactoryId(receiptItem.getReceiveFactory() != null ? receiptItem.getReceiveFactory().getId() : null)
            .receiveFactory(receiptItem.getReceiveFactory() != null ? factoryConverter.toVo(receiptItem.getReceiveFactory().getId()).orElse(null) : null)
            .receiveQty(receiveQty)
            .returnedQty(returnedQty)
            .returnableQty(receiveQty.subtract(returnedQty))
            .bulkOrderId(receiptItem.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(receiptItem.getBulkOrderId()).orElse(null))
            .bulkMaterialId(receiptItem.getBulkMaterialId())
            .purchase(materialPurchaseConverter.toVo(receiptItem.getPurchaseId()).orElse(null))
            .build();
    }

    public MaterialPurchaseReturnItemDto toItemDto(MaterialPurchaseReturnItem item) {
        if (item == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var materialPurchaseConverter = SpringUtil.getBean(MaterialPurchaseConverter.class);
        var receiptItem = materialPurchaseReceiptItemRepository.findById(item.getReceiptItemId()).orElse(null);
        var receiveQty = receiptItem != null && receiptItem.getReceiveQty() != null ? receiptItem.getReceiveQty() : BigDecimal.ZERO;
        var returnedQty = receiptItem != null && receiptItem.getReturnedQty() != null ? receiptItem.getReturnedQty() : BigDecimal.ZERO;
        var returnableQty = receiveQty.subtract(returnedQty);
        return MaterialPurchaseReturnItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .receiptItemId(item.getReceiptItemId())
            .purchaseId(item.getPurchaseId())
            .materialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .material(materialConverter.toVo(item.getMaterial() != null ? item.getMaterial().getId() : null).orElse(null))
            .supplierId(item.getSupplier() != null ? item.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(item.getSupplier() != null ? item.getSupplier().getId() : null).orElse(null))
            .receiveFactoryId(item.getReceiveFactory() != null ? item.getReceiveFactory().getId() : null)
            .receiveFactory(item.getReceiveFactory() != null ? factoryConverter.toVo(item.getReceiveFactory().getId()).orElse(null) : null)
            .returnQty(item.getReturnQty())
            .receiveQty(receiveQty)
            .returnedQty(returnedQty)
            .returnableQty(returnableQty)
            .bulkOrderId(item.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(item.getBulkOrderId()).orElse(null))
            .bulkMaterialId(item.getBulkMaterialId())
            .purchase(materialPurchaseConverter.toVo(item.getPurchaseId()).orElse(null))
            .build();
    }
}
