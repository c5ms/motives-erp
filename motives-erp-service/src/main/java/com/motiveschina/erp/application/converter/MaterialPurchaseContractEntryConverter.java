package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractEntryDto;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractEntry;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseContractEntryConverter {

    private final MaterialPurchaseContractEntryRepository repository;

    public Optional<MaterialPurchaseContractEntryDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return repository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseContractEntryDto toDto(MaterialPurchaseContractEntry entry) {
        if (entry == null) {
            return null;
        }

        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var materialPreparationConverter = SpringUtil.getBean(MaterialPrepOrderConverter.class);

        var materialVo = entry.getMaterial() != null ? materialConverter.toVo(entry.getMaterial()) : null;
        String materialColor = materialVo != null ? materialVo.getColor() : null;
        String materialSize = materialVo != null ? materialVo.getSpecification() : null;

        return MaterialPurchaseContractEntryDto.builder()
            .id(entry.getId())
            .version(entry.getVersion())
            .purchaseContractId(entry.getMaterialPurchaseContract() != null ? entry.getMaterialPurchaseContract().getId() : null)
            .materialId(entry.getMaterial() != null ? entry.getMaterial().getId() : null)
            .material(materialVo)
            .supplierId(entry.getSupplier() != null ? entry.getSupplier().getId() : null)
            .supplier(entry.getSupplier() != null ? supplierConverter.toVo(entry.getSupplier().getId()).orElse(null) : null)
            .materialColor(materialColor)
            .materialSize(materialSize)
            .quantity(entry.getQuantity())
            .unitPrice(entry.getUnitPrice())
            .totalAmountWithTax(entry.getAmount() != null ? entry.getAmount().getTotalAmountWithTax() : null)
            .totalAmount(entry.getAmount() != null ? entry.getAmount().getTotalAmount() : null)
            .taxAmount(entry.getAmount() != null ? entry.getAmount().getTaxAmount() : null)
            .bulkOrderId(entry.getBulkOrderId())
            .bulkOrder(entry.getBulkOrderId() != null ? bulkOrderConverter.toVo(entry.getBulkOrderId()).orElse(null) : null)
            .preparationId(entry.getPreparationId())
            .preparation(materialPreparationConverter.toVo(entry.getPreparationId()).orElse(null))
            .receiveFactory(entry.getReceiveFactory() != null ? factoryConverter.toVo(entry.getReceiveFactory().getId()).orElse(null) : null)
            .deliveryDate(entry.getDeliveryDate())
            .build();
    }

}

