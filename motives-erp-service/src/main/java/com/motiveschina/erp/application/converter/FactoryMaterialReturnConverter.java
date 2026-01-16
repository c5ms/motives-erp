package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.FactoryMaterialReturnDto;
import com.motiveschina.erp.application.model.dto.FactoryMaterialReturnItemDto;
import com.motiveschina.erp.domain.production.FactoryMaterialReturn;
import com.motiveschina.erp.domain.production.FactoryMaterialReturnItem;
import com.motiveschina.erp.domain.production.FactoryMaterialReturnRepository;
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
public class FactoryMaterialReturnConverter {

    private final FactoryMaterialReturnRepository factoryMaterialReturnRepository;

    public Optional<FactoryMaterialReturnDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return factoryMaterialReturnRepository.findById(id).map(this::toDto);
    }

    public FactoryMaterialReturnDto toDto(FactoryMaterialReturn returnSlip) {
        if (returnSlip == null) {
            return null;
        }
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        return FactoryMaterialReturnDto.builder()
            .id(returnSlip.getId())
            .version(returnSlip.getVersion())
            .no(returnSlip.getNo())
            .factoryId(returnSlip.getFactory() != null ? returnSlip.getFactory().getId() : null)
            .factory(factoryConverter.toVo(returnSlip.getFactory() != null ? returnSlip.getFactory().getId() : null).orElse(null))
            .verifyDate(returnSlip.getVerifyDate())
            .verifier(returnSlip.getVerifier())
            .remark(returnSlip.getRemark())
            .status(returnSlip.getStatus())
            .items(toItemDtos(returnSlip.getItems()))
            .createAt(returnSlip.getCreateAt())
            .updateAt(returnSlip.getUpdateAt())
            .build();
    }

    private List<FactoryMaterialReturnItemDto> toItemDtos(List<FactoryMaterialReturnItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public FactoryMaterialReturnItemDto toItemDto(FactoryMaterialReturnItem item) {
        if (item == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        return FactoryMaterialReturnItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .inventoryId(item.getInventoryId())
            .materialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .material(materialConverter.toVo(item.getMaterial() != null ? item.getMaterial().getId() : null).orElse(null))
            .supplierId(item.getSupplier() != null ? item.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(item.getSupplier() != null ? item.getSupplier().getId() : null).orElse(null))
            .bulkOrderId(item.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(item.getBulkOrderId()).orElse(null))
            .bulkMaterialId(item.getBulkMaterialId())
            .currentStockQty(item.getCurrentStockQty())
            .productionUseQty(item.getProductionUseQty())
            .remainderQty(item.getRemainderQty())
            .actualStockQty(item.getActualStockQty())
            .remainderRatio(item.getRemainderRatio())
            .remark(item.getRemark())
            .build();
    }
}
