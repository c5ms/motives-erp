package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReceiptItemDto;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReceipt;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReceiptItem;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReceiptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionMaterialReceiptConverter {

    private final ProductionMaterialReceiptRepository productionMaterialReceiptRepository;

    public Optional<ProductionMaterialReceiptDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return productionMaterialReceiptRepository.findById(id).map(this::toDto);
    }

    public ProductionMaterialReceiptDto toDto(ProductionMaterialReceipt receipt) {
        if (receipt == null) {
            return null;
        }
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        return ProductionMaterialReceiptDto.builder()
            .id(receipt.getId())
            .version(receipt.getVersion())
            .factoryId(receipt.getFactory() != null ? receipt.getFactory().getId() : null)
            .factory(factoryConverter.toVo(receipt.getFactory() != null ? receipt.getFactory().getId() : null).orElse(null))
            .supplierId(receipt.getSupplier() != null ? receipt.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(receipt.getSupplier() != null ? receipt.getSupplier().getId() : null).orElse(null))
            .materialCategory(receipt.getMaterialCategory())
            .no(receipt.getNo())
            .receiveDate(receipt.getReceiveDate())
            .receiver(receipt.getReceiver())
            .remark(receipt.getRemark())
            .status(receipt.getStatus())
            .items(toItemDtos(receipt.getItems()))
            .createAt(receipt.getCreateAt())
            .updateAt(receipt.getUpdateAt())
            .build();
    }

    private List<ProductionMaterialReceiptItemDto> toItemDtos(List<ProductionMaterialReceiptItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public ProductionMaterialReceiptItemDto toItemDto(ProductionMaterialReceiptItem item) {
        if (item == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var materialScheduleConverter = SpringUtil.getBean(MaterialPurchaseConverter.class);
        return ProductionMaterialReceiptItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .purchaseId(item.getPurchaseId())
            .materialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .material(materialConverter.toVo(item.getMaterial() != null ? item.getMaterial().getId() : null).orElse(null))
            .supplierId(item.getSupplier() != null ? item.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(item.getSupplier() != null ? item.getSupplier().getId() : null).orElse(null))
            .receiveQty(item.getReceiveQty())
            .bulkOrderId(item.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(item.getBulkOrderId()).orElse(null))
            .bulkMaterialId(item.getBulkMaterialId())
            .remark(item.getRemark())
            .purchase(materialScheduleConverter.toVo(item.getPurchaseId()).orElse(null))
            .build();
    }
}
