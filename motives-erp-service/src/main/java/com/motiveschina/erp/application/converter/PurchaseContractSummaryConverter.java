package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseContractSummaryDto;
import com.motiveschina.erp.application.service.support.MaterialScheduleItemAggregator;
import com.motiveschina.erp.domain.purchasev2.PurchaseContractSummary;
import com.motiveschina.erp.domain.purchasev2.PurchaseContractSummaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseContractSummaryConverter {

    private final PurchaseContractSummaryRepository repository;

    public Optional<PurchaseContractSummaryDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return repository.findById(id).map(this::toDto);
    }

    public PurchaseContractSummaryDto toDto(PurchaseContractSummary summary) {
        if (summary == null) {
            return null;
        }

        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);

        var aggregator = SpringUtil.getBean(MaterialScheduleItemAggregator.class);
        String unit = summary.getSupplierMaterial() != null ? summary.getSupplierMaterial().getUnit() : null;
        String unitLabel = aggregator.getDictLabel(MaterialScheduleItemAggregator.DICTIONARY_MATERIAL_UNIT, unit);

        return PurchaseContractSummaryDto.builder()
            .id(summary.getId())
            .version(summary.getVersion())
            .purchaseContractId(summary.getPurchaseContract() != null ? summary.getPurchaseContract().getId() : null)
            .supplierMaterialId(summary.getSupplierMaterial() != null ? summary.getSupplierMaterial().getId() : null)
            .supplierMaterial(summary.getSupplierMaterial() != null ? supplierMaterialConverter.toVo(summary.getSupplierMaterial()) : null)
            .materialId(summary.getMaterial() != null ? summary.getMaterial().getId() : null)
            .material(summary.getMaterial() != null ? materialConverter.toVo(summary.getMaterial()) : null)
            .supplierMaterialColor(summary.getSupplierMaterialColor())
            .supplierMaterialSize(summary.getSupplierMaterialSize())
            .quantity(summary.getQuantity())
            .price(summary.getPrice())
            .totalAmountWithTax(summary.getFee() != null ? summary.getFee().getTotalAmountWithTax() : null)
            .totalAmount(summary.getFee() != null ? summary.getFee().getTotalAmount() : null)
            .taxAmount(summary.getFee() != null ? summary.getFee().getTaxAmount() : null)
            .unitLabel(unitLabel)
            .build();
    }

}

