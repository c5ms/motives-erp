package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseContractSummaryDto;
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

        return PurchaseContractSummaryDto.builder()
            .id(summary.getId())
            .version(summary.getVersion())
            .purchaseContractId(summary.getPurchaseContract() != null ? summary.getPurchaseContract().getId() : null)
            .supplierMaterialId(summary.getSupplierMaterial() != null ? summary.getSupplierMaterial().getId() : null)
            .supplierMaterial(summary.getSupplierMaterial() != null ? supplierMaterialConverter.toVo(summary.getSupplierMaterial()) : null)
            .quantity(summary.getQuantity())
            .price(summary.getPrice())
            .unitLabel(summary.getUnitLabel())
            .totalAmountWithTax(summary.getContractSummaryFee() != null ? summary.getContractSummaryFee().getTotalAmountWithTax() : null)
            .totalAmount(summary.getContractSummaryFee() != null ? summary.getContractSummaryFee().getTotalAmount() : null)
            .taxAmount(summary.getContractSummaryFee() != null ? summary.getContractSummaryFee().getTaxAmount() : null)
            .build();
    }

    public PurchaseContractSummary toEntity(PurchaseContractSummaryDto dto) {
        if (dto == null) {
            return null;
        }

        var summary = Optional.ofNullable(dto.getId())
            .flatMap(repository::findById)
            .orElseGet(PurchaseContractSummary::new);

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

