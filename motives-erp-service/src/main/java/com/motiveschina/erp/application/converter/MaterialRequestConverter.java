package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestItemDto;
import com.motiveschina.erp.application.model.vo.MaterialRequestItemVo;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestItem;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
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
public class MaterialRequestConverter {

    private final MaterialRequestRepository materialRequestRepository;

    public Optional<MaterialRequestDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialRequestRepository.findById(id).map(this::toDto);
    }

    public MaterialRequestDto toDto(MaterialRequest plan) {
        if (plan == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var bulkMaterialConverter = SpringUtil.getBean(BulkMaterialConverter.class);
        var materialPreparationConverter = SpringUtil.getBean(MaterialPrepOrderConverter.class);


        return MaterialRequestDto.builder()
            .id(plan.getId())
            .version(plan.getVersion())
//            .materialId(plan.getMaterial() != null ? plan.getMaterial().getId() : null)
            .material(materialConverter.toVo(plan.getMaterial() != null ? plan.getMaterial().getId() : null).orElse(null))
//            .supplierId(plan.getSupplier() != null ? plan.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(plan.getSupplier() != null ? plan.getSupplier().getId() : null).orElse(null))
            .demandQty(plan.getQuantity().getDemandQty())
            .purchaseQty(plan.getQuantity().getPurchaseQty())
            .transferQty(plan.getQuantity().getTransferQty())
            .pendingQty(plan.getQuantity().getPendingQty())
//            .bulkMaterialId(plan.getBulkMaterialId())
            .bulkMaterial(bulkMaterialConverter.toVo(plan.getBulkMaterialId()).orElse( null))
//            .customerId(plan.getCustomer() != null ? plan.getCustomer().getId() : null)
            .customer(customerConverter.toVo(plan.getCustomer() != null ? plan.getCustomer().getId() : null).orElse(null))
            .styleNo(plan.getStyleNo())
//            .bulkOrderId(plan.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(plan.getBulkOrderId()).orElse(null))
            .preparation(materialPreparationConverter.toVo(plan.getPreparationId()).orElse(null))
            .isCompleted(plan.isCompleted())
            .isCompletable(plan.isCompletable())
            .purpose(plan.getPurpose())
            .items(toItemDtos(plan.getItems()))
            .build();
    }

    public MaterialRequestItemVo toPlanItemVo(MaterialRequestItem item) {
        if (item == null) {
            return null;
        }
        var plan = item.getPlan();
        var planPurchaseQty = plan != null ? plan.getQuantity().getPurchaseQty() : BigDecimal.ZERO;
        var planTransferQty = plan != null ? plan.getQuantity().getTransferQty() : BigDecimal.ZERO;
        var planPendingQty = plan != null ? plan.getQuantity().getPendingQty() : BigDecimal.ZERO;
        return MaterialRequestItemVo.builder()
            .id(item.getId())
            .demandQty(item.getDemandQty())
            .purchaseQty(planPurchaseQty)
            .transferQty(planTransferQty)
            .pendingQty(planPendingQty)
            .materialConsumption(item.getMaterialConsumption())
            .build();
    }

    private List<MaterialRequestItemDto> toItemDtos(List<MaterialRequestItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public MaterialRequestItemDto toItemDto(MaterialRequestItem item) {
        if (item == null) {
            return null;
        }
        var plan = item.getPlan();
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        return MaterialRequestItemDto.builder()
            .id(item.getId())
            .planId(item.getPlan() != null ? item.getPlan().getId() : null)
            .demandQty(item.getDemandQty())
            .materialConsumption(item.getMaterialConsumption())
            .bulkOrderId(item.getBulkOrderId())
            .bulkMaterialId(item.getBulkMaterialId())
            .bulkOrderItemId(item.getBulkOrderItemId())
            .bulkOrderItem(bulkOrderConverter.toItemVo(item.getBulkOrderItemId()).orElse(null))
            .customerId(item.getCustomer() != null ? item.getCustomer().getId() : null)
            .build();
    }

}
