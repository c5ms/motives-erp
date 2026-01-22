package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.BulkBomDto;
import com.motiveschina.erp.application.model.dto.BulkPlanSkuDto;
import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkBomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkBomConverter {

    private final BulkBomRepository bulkBomRepository;

    public Optional<BulkBomDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bulkBomRepository.findById(id).map(this::toDto);
    }

    public BulkBomDto toDto(BulkBom bom) {
        return toDto(bom, true);
    }

    public BulkBomDto toDto(BulkBom bom, boolean withDetail) {
        if (bom == null) {
            return null;
        }

        var bulkMaterialConverter = SpringUtil.getBean(BulkMaterialConverter.class);

        var bomDto = BulkBomDto.builder()
            .id(bom.getId())
            .version(bom.getVersion())
            .planId(bom.getBulkPlan() != null ? bom.getBulkPlan().getId() : null)
            .customerId(bom.getCustomer() != null ? bom.getCustomer().getId() : null)
            .styleNo(bom.getStyleNo())
            .configByOrder(bom.isConfigByOrder())
            .configByColor(bom.isConfigByColor())
            .configBySize(bom.isConfigBySize())
            .isConsumptionSeparated(bom.isConsumptionSeparated())
            .isDefault(bom.isDefault())
            .skus(bom.getSkus() != null ? bom.getSkus().stream()
                .map(sku -> BulkPlanSkuDto.builder()
                    .customerOrderNo(sku.getCustomerOrderNo())
                    .garmentColor(sku.getGarmentColor())
                    .garmentSize(sku.getGarmentSize())
                    .code(sku.getCode())
                    .totalQuantity(sku.getTotalQuantity())
                    .build())
                .toList() : null)
            .materialCount(bom.getMaterials() != null ? bom.getMaterials().size() : 0)
            .build();

        if (withDetail) {
            bomDto.setMaterials(
                bom.getMaterials() != null ? bom.getMaterials().stream()
                    .map(bulkMaterialConverter::toDto)
                    .toList() : null
            );
        }

        return bomDto;
    }
}
