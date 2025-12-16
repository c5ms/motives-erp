package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseItemDto;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseItem;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseItemConverter {

    private final MaterialPurchaseItemRepository materialPurchaseItemRepository;

    public Optional<MaterialPurchaseItemDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseItemRepository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseItemDto toDto(MaterialPurchaseItem item) {
        if (item == null) {
            return null;
        }

        var materialPurchaseDetailConverter = SpringUtil.getBean(MaterialPurchaseDetailConverter.class);

        return MaterialPurchaseItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .materialPlanId(item.getMaterialPlanId())
            .salesOrderId(item.getSalesOrderId())
            .materialCategory(item.getMaterialCategory())
            .demandQty(item.getDemandQty())
            .acquiredQty(item.getAcquiredQty())
            .materialPurchaseOrderId(item.getMaterialPurchaseOrder() != null ? item.getMaterialPurchaseOrder().getId() : null)
            .totalAmountWithTax(item.getMaterialPurchaseItemFee() != null ? item.getMaterialPurchaseItemFee().getTotalAmountWithTax() : null)
            .totalAmount(item.getMaterialPurchaseItemFee() != null ? item.getMaterialPurchaseItemFee().getTotalAmount() : null)
            .taxAmount(item.getMaterialPurchaseItemFee() != null ? item.getMaterialPurchaseItemFee().getTaxAmount() : null)
            .details(item.getDetails() != null ? item.getDetails().stream().map(materialPurchaseDetailConverter::toDto).collect(Collectors.toList()) : null)
            .build();
    }
}

