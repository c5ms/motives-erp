package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.DeliveryPlanDto;
import com.motiveschina.erp.application.model.dto.DeliveryRequirementDto;
import com.motiveschina.erp.domain.plan.delivery.DeliveryPlan;
import com.motiveschina.erp.domain.plan.delivery.DeliveryRequirement;
import com.motiveschina.erp.domain.plan.delivery.DeliveryPlanRepository;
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
public class DeliveryPlanConverter {

    private final DeliveryPlanRepository deliveryPlanRepository;

    public Optional<DeliveryPlanDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return deliveryPlanRepository.findById(id).map(this::toDto);
    }

    public DeliveryPlanDto toDto(DeliveryPlan plan) {
        if (plan == null) {
            return null;
        }
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        return DeliveryPlanDto.builder()
            .id(plan.getId())
            .version(plan.getVersion())
            .createAt(plan.getCreateAt())
            .updateAt(plan.getUpdateAt())
            .orderId(plan.getOrderId())
            .salesOrder(salesOrderConverter.toVo(plan.getOrderId()).orElse(null))
            .customerId(plan.getCustomer() != null ? plan.getCustomer().getId() : null)
            .customer(customerConverter.toVo(plan.getCustomer() != null ? plan.getCustomer().getId() : null).orElse(null))
            .styleNo(plan.getStyleNo())
            .type(plan.getType())
            .status(plan.getStatus())
            .deliveryPending(plan.getQuantity() != null ? plan.getQuantity().getDeliveryPending() : null)
            .deliveryActual(plan.getQuantity() != null ? plan.getQuantity().getDeliveryActual() : null)
            .items(toItemDtos(plan.getItems()))
            .build();
    }

    private List<DeliveryRequirementDto> toItemDtos(List<DeliveryRequirement> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public DeliveryRequirementDto toItemDto(DeliveryRequirement requirement) {
        if (requirement == null) {
            return null;
        }
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        return DeliveryRequirementDto.builder()
            .id(requirement.getId())
            .planId(requirement.getPlan() != null ? requirement.getPlan().getId() : null)
            .quantity(requirement.getQuantity())
            .orderItemId(requirement.getOrderItemId())
            .salesOrderItem(salesOrderConverter.toItemVo(requirement.getOrderItemId()).orElse(null))
            .deliveryPending(requirement.getProgress() != null ? requirement.getProgress().getDeliveryPending() : null)
            .deliveryActual(requirement.getProgress() != null ? requirement.getProgress().getDeliveryActual() : null)
            .type(requirement.getType())
            .build();
    }
}
