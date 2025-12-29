package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPlanDto;
import com.motiveschina.erp.application.model.dto.MaterialPlanItemDto;
import com.motiveschina.erp.application.model.vo.BulkMaterialVo;
import com.motiveschina.erp.application.model.vo.MaterialPlanItemVo;
import com.motiveschina.erp.domain.plan.material.MaterialPlan;
import com.motiveschina.erp.domain.plan.material.MaterialPlanItem;
import com.motiveschina.erp.domain.plan.material.MaterialPlanRepository;
import com.motiveschina.erp.domain.order.BulkMaterialRepository;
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
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var bulkMaterialRepository = SpringUtil.getBean(BulkMaterialRepository.class);

        var bulkMaterialVo = Optional.ofNullable(plan.getBulkMaterialId())
            .flatMap(bulkMaterialRepository::findById)
            .map(bulkMaterial -> BulkMaterialVo.builder()
                .id(bulkMaterial.getId())
                .category(bulkMaterial.getCategory())
                .part(bulkMaterial.getPart())
                .type(bulkMaterial.getType())
                .specification(bulkMaterial.getSpecification())
                .composition(bulkMaterial.getComposition())
                .consumption(bulkMaterial.getConsumption())
                .lossRate(bulkMaterial.getLossRate())
                .unit(bulkMaterial.getUnit())
                .width(bulkMaterial.getWidth())
                .gramWeight(bulkMaterial.getGramWeight())
                .build())
            .orElse(null);

        return MaterialPlanDto.builder()
            .id(plan.getId())
            .materialId(plan.getMaterial() != null ? plan.getMaterial().getId() : null)
            .material(materialConverter.toVo(plan.getMaterial() != null ? plan.getMaterial().getId() : null).orElse(null))
            .demandQty(plan.getQuantity() != null ? plan.getQuantity().getDemandQty() : null)
            .acquiredQty(plan.getQuantity() != null ? plan.getQuantity().getAcquiredQty() : null)
            .pendingQty(plan.getQuantity() != null ? plan.getQuantity().getPendingQty() : null)
            .bulkMaterialId(plan.getBulkMaterialId())
            .bulkMaterial(bulkMaterialVo)
            .customerId(plan.getCustomer() != null ? plan.getCustomer().getId() : null)
            .customer(customerConverter.toVo(plan.getCustomer() != null ? plan.getCustomer().getId() : null).orElse(null))
            .styleNo(plan.getStyleNo())
            .bulkOrderId(plan.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(plan.getBulkOrderId()).orElse(null))
            .purchaseCompleted(plan.getPurchaseCompleted())
            .materialCategory(plan.getMaterialCategory())
            .items(toItemDtos(plan.getItems()))
            .build();
    }

    public MaterialPlanItemVo toPlanItemVo(MaterialPlanItem item) {
        if (item == null) {
            return null;
        }
        return MaterialPlanItemVo.builder()
            .id(item.getId())
            .demandQty(item.getQuantity() != null ? item.getQuantity().getDemandQty() : null)
            .acquiredQty(item.getQuantity() != null ? item.getQuantity().getAcquiredQty() : null)
            .pendingQty(item.getQuantity() != null ? item.getQuantity().getPendingQty() : null)
            .materialColor(item.getConfig() != null ? item.getConfig().getMaterialColor() : null)
            .materialSize(item.getConfig() != null ? item.getConfig().getMaterialSize() : null)
            .materialConsumption(item.getConfig() != null ? item.getConfig().getMaterialConsumption() : null)
            .materialLossRate(item.getConfig() != null ? item.getConfig().getMaterialLossRate() : null)
            .materialCategory(item.getMaterialCategory())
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
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        return MaterialPlanItemDto.builder()
            .id(item.getId())
            .planId(item.getPlan() != null ? item.getPlan().getId() : null)
            .bulkOrderItemId(item.getBulkOrderItemId())
            .bulkOrderItem(bulkOrderConverter.toItemVo(item.getBulkOrderItemId()).orElse(null))
            .demandQty(item.getQuantity() != null ? item.getQuantity().getDemandQty() : null)
            .acquiredQty(item.getQuantity() != null ? item.getQuantity().getAcquiredQty() : null)
            .pendingQty(item.getQuantity() != null ? item.getQuantity().getPendingQty() : null)
            .materialColor(item.getConfig() != null ? item.getConfig().getMaterialColor() : null)
            .materialSize(item.getConfig() != null ? item.getConfig().getMaterialSize() : null)
            .materialConsumption(item.getConfig() != null ? item.getConfig().getMaterialConsumption() : null)
            .materialLossRate(item.getConfig() != null ? item.getConfig().getMaterialLossRate() : null)
            .materialCategory(item.getMaterialCategory())
            .build();
    }

}
