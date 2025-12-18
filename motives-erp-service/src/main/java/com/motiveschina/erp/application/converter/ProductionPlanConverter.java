package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionPlanDto;
import com.motiveschina.erp.application.model.dto.ProductionPlanItemDto;
import com.motiveschina.erp.domain.plan.production.ProductionPlan;
import com.motiveschina.erp.domain.plan.production.ProductionPlanItem;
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
            .salesOrderId(plan.getSalesOrderId())
            .salesOrder(salesOrderConverter.toVo(plan.getSalesOrderId()).orElse(null))
            .customerId(plan.getCustomer() != null ? plan.getCustomer().getId() : null)
            .customer(customerConverter.toVo(plan.getCustomer() != null ? plan.getCustomer().getId() : null).orElse(null))
            .styleNo(plan.getStyleNo())
            .scheduleCompleted(plan.getScheduleCompleted())
            .productionCompleted(plan.getProductionCompleted())
            .pending(plan.getQuantity() != null ? plan.getQuantity().getPending() : null)
            .scheduled(plan.getQuantity() != null ? plan.getQuantity().getScheduled() : null)
            .produced(plan.getQuantity() != null ? plan.getQuantity().getProduced() : null)
            .items(toItemDtos(plan.getItems()))
            .build();
    }

    private List<ProductionPlanItemDto> toItemDtos(List<ProductionPlanItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public ProductionPlanItemDto toItemDto(ProductionPlanItem item) {
        if (item == null) {
            return null;
        }
        return ProductionPlanItemDto.builder()
            .id(item.getId())
            .planId(item.getPlan() != null ? item.getPlan().getId() : null)
            .type(item.getType())
            .salesOrderItemId(item.getSalesOrderItemId())
            .salesOrderItem(salesOrderConverter.toItemVo(item.getSalesOrderItemId()).orElse(null))
            .pending(item.getQuantity() != null ? item.getQuantity().getPending() : null)
            .scheduled(item.getQuantity() != null ? item.getQuantity().getScheduled() : null)
            .produced(item.getQuantity() != null ? item.getQuantity().getProduced() : null)
            .build();
    }
}
