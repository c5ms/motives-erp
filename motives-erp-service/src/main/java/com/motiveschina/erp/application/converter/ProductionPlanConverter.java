package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionPlanDto;
import com.motiveschina.erp.application.model.dto.ProductionPlanItemDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleItemDto;
import com.motiveschina.erp.application.model.vo.ProductionPlanItemVo;
import com.motiveschina.erp.domain.plan.production.ProductionPlan;
import com.motiveschina.erp.domain.plan.production.ProductionPlanItem;
import com.motiveschina.erp.domain.plan.production.ProductionPlanRepository;
import com.motiveschina.erp.domain.plan.production.ProductionSchedule;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleItem;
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
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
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
            .demand(plan.getQuantity() != null ? plan.getQuantity().getDemand() : null)
            .scheduled(plan.getQuantity() != null ? plan.getQuantity().getScheduled() : null)
            .produced(plan.getQuantity() != null ? plan.getQuantity().getProduced() : null)
            .totalAmount(plan.getTotalAmount())
            .items(toItemDtos(plan.getItems()))
            .schedules(toScheduleDtos(plan.getSchedules()))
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
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        return ProductionPlanItemDto.builder()
            .id(item.getId())
            .planId(item.getPlan() != null ? item.getPlan().getId() : null)
            .type(item.getType())
            .salesOrderItemId(item.getSalesOrderItemId())
            .salesOrderItem(salesOrderConverter.toItemVo(item.getSalesOrderItemId()).orElse(null))
            .demand(item.getQuantity() != null ? item.getQuantity().getDemand() : null)
            .scheduled(item.getQuantity() != null ? item.getQuantity().getScheduled() : null)
            .produced(item.getQuantity() != null ? item.getQuantity().getProduced() : null)
            .build();
    }

    public ProductionPlanItemVo toPlanItemVo(ProductionPlanItem item) {
        if (item == null) {
            return null;
        }
        return ProductionPlanItemVo.builder()
            .id(item.getId())
            .type(item.getType())
            .salesOrderItemId(item.getSalesOrderItemId())
            .demand(item.getQuantity() != null ? item.getQuantity().getDemand() : null)
            .scheduled(item.getQuantity() != null ? item.getQuantity().getScheduled() : null)
            .produced(item.getQuantity() != null ? item.getQuantity().getProduced() : null)
            .build();
    }

    private List<ProductionScheduleDto> toScheduleDtos(List<ProductionSchedule> schedules) {
        if (schedules == null || schedules.isEmpty()) {
            return Collections.emptyList();
        }
        var productionScheduleConverter = SpringUtil.getBean(ProductionScheduleConverter.class);
        return schedules.stream()
            .map(productionScheduleConverter::toDto)
            .collect(Collectors.toList());
    }
}
