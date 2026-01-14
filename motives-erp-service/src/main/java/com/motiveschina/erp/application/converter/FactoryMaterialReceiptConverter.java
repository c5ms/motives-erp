package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.FactoryMaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.FactoryMaterialReceiptItemDto;
import com.motiveschina.erp.domain.production.FactoryMaterialReceipt;
import com.motiveschina.erp.domain.production.FactoryMaterialReceiptItem;
import com.motiveschina.erp.domain.production.FactoryMaterialReceiptRepository;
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
public class FactoryMaterialReceiptConverter {

    private final FactoryMaterialReceiptRepository factoryMaterialReceiptRepository;

    public Optional<FactoryMaterialReceiptDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return factoryMaterialReceiptRepository.findById(id).map(this::toDto);
    }

    public FactoryMaterialReceiptDto toDto(FactoryMaterialReceipt receipt) {
        if (receipt == null) {
            return null;
        }
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        return FactoryMaterialReceiptDto.builder()
            .id(receipt.getId())
            .version(receipt.getVersion())
            .no(receipt.getNo())
            .factoryId(receipt.getFactory() != null ? receipt.getFactory().getId() : null)
            .factory(factoryConverter.toVo(receipt.getFactory() != null ? receipt.getFactory().getId() : null).orElse(null))
            .receiptDate(receipt.getReceiptDate())
            .receiver(receipt.getReceiver())
            .remark(receipt.getRemark())
            .status(receipt.getStatus())
            .items(toItemDtos(receipt.getItems()))
            .createAt(receipt.getCreateAt())
            .updateAt(receipt.getUpdateAt())
            .build();
    }

    private List<FactoryMaterialReceiptItemDto> toItemDtos(List<FactoryMaterialReceiptItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public FactoryMaterialReceiptItemDto toItemDto(FactoryMaterialReceiptItem item) {
        if (item == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var materialScheduleConverter = SpringUtil.getBean(MaterialScheduleConverter.class);
        return FactoryMaterialReceiptItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .scheduleId(item.getScheduleId())
            .materialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .material(materialConverter.toVo(item.getMaterial() != null ? item.getMaterial().getId() : null).orElse(null))
            .supplierId(item.getSupplier() != null ? item.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(item.getSupplier() != null ? item.getSupplier().getId() : null).orElse(null))
            .receiveQty(item.getReceiveQty())
            .bulkOrderId(item.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(item.getBulkOrderId()).orElse(null))
            .bulkMaterialId(item.getBulkMaterialId())
            .remark(item.getRemark())
            .schedule(materialScheduleConverter.toVo(item.getScheduleId()).orElse(null))
            .build();
    }
}
