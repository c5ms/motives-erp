package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPlanDtoV2;
import com.motiveschina.erp.application.model.dto.MaterialPlanItemDto;
import com.motiveschina.erp.application.model.vo.MaterialPlanItemVo;
import com.motiveschina.erp.domain.plan.materialv2.MaterialPlanV2;
import com.motiveschina.erp.domain.plan.materialv2.MaterialPlanItem;
import com.motiveschina.erp.domain.plan.materialv2.MaterialPlanRepositoryV2;
import com.motiveschina.erp.domain.order.SalesOrderMaterialRepository;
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
public class MaterialPlanConverterV2 {

    private final MaterialPlanRepositoryV2 materialPlanRepositoryV2;

    public Optional<MaterialPlanDtoV2> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPlanRepositoryV2.findById(id).map(this::toDto);
    }

    public MaterialPlanDtoV2 toDto(MaterialPlanV2 plan) {
        if (plan == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        var salesOrderMaterialRepository = SpringUtil.getBean(SalesOrderMaterialRepository.class);

        var salesOrderMaterialVo = Optional.ofNullable(plan.getSalesOrderMaterialId())
            .flatMap(salesOrderMaterialRepository::findById)
            .map(salesOrderMaterial -> com.motiveschina.erp.application.model.vo.SalesOrderMaterialVo.builder()
                .id(salesOrderMaterial.getId())
                .category(salesOrderMaterial.getCategory())
                .part(salesOrderMaterial.getPart())
                .subcategory(salesOrderMaterial.getSubcategory())
                .specification(salesOrderMaterial.getSpecification())
                .composition(salesOrderMaterial.getComposition())
                .consumption(salesOrderMaterial.getConsumption())
                .lossRate(salesOrderMaterial.getLossRate())
                .unit(salesOrderMaterial.getUnit())
                .width(salesOrderMaterial.getWidth())
                .gramWeight(salesOrderMaterial.getGramWeight())
                .build())
            .orElse(null);

        return MaterialPlanDtoV2.builder()
            .id(plan.getId())
            .materialId(plan.getMaterial() != null ? plan.getMaterial().getId() : null)
            .material(materialConverter.toVo(plan.getMaterial() != null ? plan.getMaterial().getId() : null).orElse(null))
            .demandQty(plan.getQuantity() != null ? plan.getQuantity().getDemandQty() : null)
            .acquiredQty(plan.getQuantity() != null ? plan.getQuantity().getAcquiredQty() : null)
            .pendingQty(plan.getQuantity() != null ? plan.getQuantity().getPendingQty() : null)
            .salesOrderMaterialId(plan.getSalesOrderMaterialId())
            .salesOrderMaterial(salesOrderMaterialVo)
            .customerId(plan.getCustomer() != null ? plan.getCustomer().getId() : null)
            .customer(customerConverter.toVo(plan.getCustomer() != null ? plan.getCustomer().getId() : null).orElse(null))
            .styleNo(plan.getStyleNo())
            .salesOrderId(plan.getSalesOrderId())
            .salesOrder(salesOrderConverter.toVo(plan.getSalesOrderId()).orElse(null))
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
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        return MaterialPlanItemDto.builder()
            .id(item.getId())
            .planId(item.getPlan() != null ? item.getPlan().getId() : null)
            .salesOrderItemId(item.getSalesOrderItemId())
            .salesOrderItem(salesOrderConverter.toItemVo(item.getSalesOrderItemId()).orElse(null))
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
