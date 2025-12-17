package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialFulfillmentDto;
import com.motiveschina.erp.application.model.dto.MaterialPlanDto;
import com.motiveschina.erp.application.model.dto.MaterialRequirementDto;
import com.motiveschina.erp.application.model.vo.MaterialPlanVo;
import com.motiveschina.erp.application.model.vo.SalesOrderMaterialVo;
import com.motiveschina.erp.domain.plan.material.MaterialFulfillment;
import com.motiveschina.erp.domain.plan.material.MaterialPlan;
import com.motiveschina.erp.domain.plan.material.MaterialPlanRepository;
import com.motiveschina.erp.domain.plan.material.MaterialRequirement;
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
public class MaterialPlanConverter {

    private final MaterialPlanRepository materialPlanRepository;

    public Optional<MaterialPlanDto> toPlanDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPlanRepository.findById(id).map(this::toPlanDto);
    }

    /**
     * 对外统一的 VO 转换方法，保持与其他 Converter 一致的命名
     */
    public Optional<MaterialPlanVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPlanRepository.findById(id).map(this::toVo);
    }

    public MaterialPlanDto toPlanDto(MaterialPlan plan) {
        if (plan == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(com.motiveschina.erp.application.converter.MaterialConverter.class);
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
                .build())
            .orElse(null);

        return MaterialPlanDto.builder()
            .id(plan.getId())
            .materialId(plan.getMaterial() != null ? plan.getMaterial().getId() : null)
            .material(materialConverter.toVo(plan.getMaterial() != null ? plan.getMaterial().getId() : null).orElse(null))
            .demandQty(plan.getQuantity() != null ? plan.getQuantity().getDemandQty() : null)
            .acquiredQty(plan.getQuantity() != null ? plan.getQuantity().getAcquiredQty() : null)
            .pendingQty(plan.getQuantity() != null ? plan.getQuantity().getPendingQty() : null)
            .status(plan.getStatus())
            .salesOrderMaterialId(plan.getSalesOrderMaterialId())
            .salesOrderMaterial(salesOrderMaterialVo)
            .customerId(plan.getCustomer() != null ? plan.getCustomer().getId() : null)
            .customer(customerConverter.toVo(plan.getCustomer() != null ? plan.getCustomer().getId() : null).orElse(null))
            .styleNo(plan.getStyleNo())
            .type(plan.getType())
            .salesOrderId(plan.getSalesOrderId())
            .salesOrder(salesOrderConverter.toVo(plan.getSalesOrderId()).orElse(null))
            .requirements(toRequirementDtos(plan.getRequirements()))
            .build();
    }

    public MaterialPlanVo toVo(MaterialPlan plan) {
        if (plan == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(com.motiveschina.erp.application.converter.MaterialConverter.class);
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
                .build())
            .orElse(null);

        return MaterialPlanVo.builder()
            .id(plan.getId())
            .materialId(plan.getMaterial() != null ? plan.getMaterial().getId() : null)
            .material(materialConverter.toVo(plan.getMaterial() != null ? plan.getMaterial().getId() : null).orElse(null))
            .demandQty(plan.getQuantity() != null ? plan.getQuantity().getDemandQty() : null)
            .acquiredQty(plan.getQuantity() != null ? plan.getQuantity().getAcquiredQty() : null)
            .pendingQty(plan.getQuantity() != null ? plan.getQuantity().getPendingQty() : null)
            .status(plan.getStatus())
            .salesOrderMaterialId(plan.getSalesOrderMaterialId())
            .salesOrderMaterial(salesOrderMaterialVo)
            .customerId(plan.getCustomer() != null ? plan.getCustomer().getId() : null)
            .customer(customerConverter.toVo(plan.getCustomer() != null ? plan.getCustomer().getId() : null).orElse(null))
            .styleNo(plan.getStyleNo())
            .type(plan.getType())
            .salesOrderId(plan.getSalesOrderId())
            .salesOrder(salesOrderConverter.toVo(plan.getSalesOrderId()).orElse(null))
            .requirements(toRequirementDtos(plan.getRequirements()))
            .build();
    }

    public Optional<MaterialRequirementDto> toRequirementDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.empty();
    }

    public MaterialRequirementDto toRequirementDto(MaterialRequirement requirement) {
        if (requirement == null) {
            return null;
        }
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);

        return MaterialRequirementDto.builder()
            .id(requirement.getId())
            .planId(requirement.getPlan() != null ? requirement.getPlan().getId() : null)
            .materialId(requirement.getMaterial() != null ? requirement.getMaterial().getId() : null)
            .materialColor(requirement.getConfig().getMaterialColor())
            .materialSize(requirement.getConfig().getMaterialSize())
            .materialConsumption(requirement.getConfig().getMaterialConsumption())
            .materialLossRate(requirement.getConfig().getMaterialLossRate())
            .demandQty(requirement.getQuantity() != null ? requirement.getQuantity().getDemandQty() : null)
            .acquiredQty(requirement.getQuantity() != null ? requirement.getQuantity().getAcquiredQty() : null)
            .pendingQty(requirement.getQuantity() != null ? requirement.getQuantity().getPendingQty() : null)
            .status(requirement.getStatus())
            .customerId(requirement.getCustomer() != null ? requirement.getCustomer().getId() : null)
            .styleNo(requirement.getStyleNo())
            .salesOrderId(requirement.getSalesOrderId())
            .salesOrderItemId(requirement.getSalesOrderItemId())
            .salesOrderItem(salesOrderConverter.toItemVo( requirement.getSalesOrderItemId()).orElse(null))
            .build();
    }

    public MaterialFulfillmentDto toFulfillmentDto(MaterialFulfillment fulfillment) {
        if (fulfillment == null) {
            return null;
        }
        return MaterialFulfillmentDto.builder()
            .id(fulfillment.getId())
            .requirementId(fulfillment.getRequirement() != null ? fulfillment.getRequirement().getId() : null)
            .type(fulfillment.getType())
            .purchaseOrderId(fulfillment.getPurchaseOrderId())
            .purchaseItemId(fulfillment.getPurchaseItemId())
            .transferOrderId(fulfillment.getTransferOrderId())
            .qty(fulfillment.getQty())
            .build();
    }

    private List<MaterialRequirementDto> toRequirementDtos(List<MaterialRequirement> requirements) {
        if (requirements == null || requirements.isEmpty()) {
            return Collections.emptyList();
        }
        return requirements.stream()
            .map(this::toRequirementDto)
            .collect(Collectors.toList());
    }

    private List<MaterialFulfillmentDto> toFulfillmentDtos(List<MaterialFulfillment> fulfills) {
        if (fulfills == null || fulfills.isEmpty()) {
            return Collections.emptyList();
        }
        return fulfills.stream()
            .map(this::toFulfillmentDto)
            .collect(Collectors.toList());
    }
}

