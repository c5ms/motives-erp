package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionPlanDto;
import com.motiveschina.erp.application.model.dto.ProductionRequirementDto;
import com.motiveschina.erp.domain.plan.production.ProductionPlan;
import com.motiveschina.erp.domain.plan.production.ProductionRequirement;
import com.motiveschina.erp.domain.plan.production.ProductionPlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionPlanConverter {

    private final ProductionPlanRepository productionPlanRepository;
    private final CustomerConverter customerConverter;
    private final SalesOrderConverter salesOrderConverter;

    public Optional<ProductionPlanDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return productionPlanRepository.findById(id).map(this::toDto);
    }

    public ProductionPlanDto toDto(ProductionPlan plan) {
        if (plan == null) {
            return null;
        }
        return ProductionPlanDto.builder()
            .id(plan.getId())
            .version(plan.getVersion())
            .createAt(plan.getCreateAt())
            .updateAt(plan.getUpdateAt())
            .orderId(plan.getSalesOrderId())
            .salesOrder(salesOrderConverter.toVo(plan.getSalesOrderId()).orElse(null))
            .customerId(plan.getCustomer() != null ? plan.getCustomer().getId() : null)
            .customer(customerConverter.toVo(plan.getCustomer() != null ? plan.getCustomer().getId() : null).orElse(null))
            .styleNo(plan.getStyleNo())
            .type(plan.getType())
            .scheduleStatus(plan.getScheduleStatus())
            .productionStatus(plan.getProductionStatus())
            .schedulePending(plan.getQuantity() != null ? plan.getQuantity().getSchedulePending() : null)
            .scheduleActual(plan.getQuantity() != null ? plan.getQuantity().getScheduleActual() : null)
            .productionPending(plan.getQuantity() != null ? plan.getQuantity().getProductionPending() : null)
            .productionActual(plan.getQuantity() != null ? plan.getQuantity().getProductionActual() : null)
            .items(toItemDtos(plan.getItems()))
            .build();
    }

    private List<ProductionRequirementDto> toItemDtos(List<ProductionRequirement> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public ProductionRequirementDto toItemDto(ProductionRequirement requirement) {
        if (requirement == null) {
            return null;
        }
        return ProductionRequirementDto.builder()
            .id(requirement.getId())
            .planId(requirement.getPlan() != null ? requirement.getPlan().getId() : null)
            .quantity(requirement.getQuantity())
            .orderItemId(requirement.getSalesOrderItemId())
            .salesOrderItem(salesOrderConverter.toItemVo(requirement.getSalesOrderItemId()).orElse(null))
            .schedulePending(requirement.getProgress() != null ? requirement.getProgress().getSchedulePending() : null)
            .scheduleActual(requirement.getProgress() != null ? requirement.getProgress().getScheduleActual() : null)
            .productionPending(requirement.getProgress() != null ? requirement.getProgress().getProductionPending() : null)
            .productionActual(requirement.getProgress() != null ? requirement.getProgress().getProductionActual() : null)
            .type(requirement.getType())
            .build();
    }

    public Optional<com.motiveschina.erp.application.model.vo.ProductionPlanVo> toVo(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return productionPlanRepository.findById(id).map(this::toVo);
    }

    public com.motiveschina.erp.application.model.vo.ProductionPlanVo toVo(ProductionPlan plan) {
        if (plan == null) {
            return null;
        }
        return com.motiveschina.erp.application.model.vo.ProductionPlanVo.builder()
            .id(plan.getId())
            .orderId(plan.getSalesOrderId())
            .customerId(plan.getCustomer() != null ? plan.getCustomer().getId() : null)
            .styleNo(plan.getStyleNo())
            .type(plan.getType())
            .scheduleStatus(plan.getScheduleStatus())
            .productionStatus(plan.getProductionStatus())
            .schedulePending(plan.getQuantity() != null ? plan.getQuantity().getSchedulePending() : null)
            .scheduleActual(plan.getQuantity() != null ? plan.getQuantity().getScheduleActual() : null)
            .productionPending(plan.getQuantity() != null ? plan.getQuantity().getProductionPending() : null)
            .productionActual(plan.getQuantity() != null ? plan.getQuantity().getProductionActual() : null)
            .build();
    }
}
