package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPlanDto;
import com.motiveschina.erp.application.model.dto.MaterialPlanItemDto;
import com.motiveschina.erp.application.model.vo.MaterialPlanItemVo;
import com.motiveschina.erp.domain.plan.material.MaterialPlan;
import com.motiveschina.erp.domain.plan.material.MaterialPlanItem;
import com.motiveschina.erp.domain.plan.material.MaterialPlanRepository;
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
public class MaterialPlanConverter {

    private final MaterialPlanRepository materialPlanRepository;

    public Optional<MaterialPlanDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPlanRepository.findById(id).map(this::toDto);
    }

    public MaterialPlanDto toDto(MaterialPlan plan) {
        if (plan == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var bulkMaterialConverter = SpringUtil.getBean(BulkMaterialConverter.class);
        var materialPreparationConverter = SpringUtil.getBean(MaterialPreparationConverter.class);


        return MaterialPlanDto.builder()
            .id(plan.getId())
//            .materialId(plan.getMaterial() != null ? plan.getMaterial().getId() : null)
            .material(materialConverter.toVo(plan.getMaterial() != null ? plan.getMaterial().getId() : null).orElse(null))
//            .supplierId(plan.getSupplier() != null ? plan.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(plan.getSupplier() != null ? plan.getSupplier().getId() : null).orElse(null))
            .demandQty(plan.getQuantity() != null ? plan.getQuantity().getDemandQty() : null)
            .purchaseQty(plan.getQuantity() != null ? plan.getQuantity().getPurchaseQty() : null)
            .transferQty(plan.getQuantity() != null ? plan.getQuantity().getTransferQty() : null)
            .pendingQty(plan.getQuantity() != null ? plan.getQuantity().getPendingQty() : null)
//            .bulkMaterialId(plan.getBulkMaterialId())
            .bulkMaterial(bulkMaterialConverter.toVo(plan.getBulkMaterialId()).orElse( null))
//            .customerId(plan.getCustomer() != null ? plan.getCustomer().getId() : null)
            .customer(customerConverter.toVo(plan.getCustomer() != null ? plan.getCustomer().getId() : null).orElse(null))
            .styleNo(plan.getStyleNo())
//            .bulkOrderId(plan.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(plan.getBulkOrderId()).orElse(null))
            .preparation(materialPreparationConverter.toVo(plan.getPreparationId()).orElse(null))
            .purchaseCompleted(plan.isPurchaseCompleted())
            .materialColor(plan.getMaterialColor())
            .materialSize(plan.getMaterialSize())
            .purpose(plan.getPurpose())
            .items(toItemDtos(plan.getItems()))
            .build();
    }

    public MaterialPlanItemVo toPlanItemVo(MaterialPlanItem item) {
        if (item == null) {
            return null;
        }
        var plan = item.getPlan();
        var planPurchaseQty = plan != null && plan.getQuantity() != null ? plan.getQuantity().getPurchaseQty() : BigDecimal.ZERO;
        var planTransferQty = plan != null && plan.getQuantity() != null ? plan.getQuantity().getTransferQty() : BigDecimal.ZERO;
        var planPendingQty = plan != null && plan.getQuantity() != null ? plan.getQuantity().getPendingQty() : BigDecimal.ZERO;
        return MaterialPlanItemVo.builder()
            .id(item.getId())
            .demandQty(item.getDemandQty())
            .purchaseQty(planPurchaseQty)
            .transferQty(planTransferQty)
            .pendingQty(planPendingQty)
            .materialColor(item.getMaterialColor())
            .materialSize(item.getMaterialSize())
            .materialConsumption(item.getMaterialConsumption())
            .materialLossRate(item.getMaterialLossRate())
            .build();
    }

    private List<MaterialPlanItemDto> toItemDtos(List<MaterialPlanItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public MaterialPlanItemDto toItemDto(MaterialPlanItem item) {
        if (item == null) {
            return null;
        }
        var plan = item.getPlan();
        var planPurchaseQty = plan != null && plan.getQuantity() != null ? plan.getQuantity().getPurchaseQty() : BigDecimal.ZERO;
        var planTransferQty = plan != null && plan.getQuantity() != null ? plan.getQuantity().getTransferQty() : BigDecimal.ZERO;
        var planPendingQty = plan != null && plan.getQuantity() != null ? plan.getQuantity().getPendingQty() : BigDecimal.ZERO;
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        return MaterialPlanItemDto.builder()
            .id(item.getId())
            .planId(item.getPlan() != null ? item.getPlan().getId() : null)
            .demandQty(item.getDemandQty())
            .purchaseQty(planPurchaseQty)
            .transferQty(planTransferQty)
            .pendingQty(planPendingQty)
            .materialColor(item.getMaterialColor())
            .materialSize(item.getMaterialSize())
            .materialConsumption(item.getMaterialConsumption())
            .materialLossRate(item.getMaterialLossRate())
            .bulkOrderId(item.getBulkOrderId())
            .bulkMaterialId(item.getBulkMaterialId())
            .bulkOrderItemId(item.getBulkOrderItemId())
            .bulkOrderItem(bulkOrderConverter.toItemVo(item.getBulkOrderItemId()).orElse(null))
            .customerId(item.getCustomer() != null ? item.getCustomer().getId() : null)
            .build();
    }

}
