package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractSummaryDto;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseContractSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseContractSummaryConverter {

    public Optional<MaterialPurchaseContractSummaryDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        var repository = SpringUtil.getBean(com.motiveschina.erp.domain.purchase.MaterialPurchaseContractSummaryRepository.class);
        return repository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseContractSummaryDto toDto(MaterialPurchaseContractSummary summary) {
        if (summary == null) {
            return null;
        }

        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);

        return MaterialPurchaseContractSummaryDto.builder()
            .id(summary.getId())
            .version(summary.getVersion())
            .materialPurchaseOrderId(summary.getMaterialPurchaseOrder() != null ? summary.getMaterialPurchaseOrder().getId() : null)
            .materialPurchaseContractId(summary.getMaterialPurchaseContract() != null ? summary.getMaterialPurchaseContract().getId() : null)
            .supplierMaterialId(summary.getSupplierMaterial() != null ? summary.getSupplierMaterial().getId() : null)
            .supplierMaterial(summary.getSupplierMaterial() != null ? supplierMaterialConverter.toVo(summary.getSupplierMaterial()) : null)
            .quantity(summary.getQuantity())
            .price(summary.getPrice())
            .unitLabel(summary.getUnitLabel())
            .build();
    }

    public MaterialPurchaseContractSummary toEntity(MaterialPurchaseContractSummaryDto dto) {
        if (dto == null) {
            return null;
        }

        var summary = new MaterialPurchaseContractSummary();
        summary.setId(dto.getId());
        summary.setVersion(dto.getVersion());
        if (dto.getSupplierMaterialId() != null) {
            var supplierMaterialRepository = SpringUtil.getBean(com.motiveschina.erp.domain.common.material.SupplierMaterialRepository.class);
            supplierMaterialRepository.findById(dto.getSupplierMaterialId()).ifPresent(summary::setSupplierMaterial);
        }
        summary.setQuantity(dto.getQuantity());
        summary.setPrice(dto.getPrice());
        summary.setUnitLabel(dto.getUnitLabel());
        return summary;
    }
}

