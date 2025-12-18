package com.motiveschina.erp.application.converter;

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
    private final CustomerConverter customerConverter;
    private final SalesOrderConverter salesOrderConverter;
    private final FactoryConverter factoryConverter;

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
        return schedules.stream()
            .map(this::toScheduleDto)
            .collect(Collectors.toList());
    }

    public ProductionScheduleDto toScheduleDto(ProductionSchedule schedule) {
        if (schedule == null) {
            return null;
        }
        return ProductionScheduleDto.builder()
            .id(schedule.getId())
            .planId(schedule.getPlan() != null ? schedule.getPlan().getId() : null)
            .factoryId(schedule.getFactory() != null ? schedule.getFactory().getId() : null)
            .factory(factoryConverter.toVo(schedule.getFactory() != null ? schedule.getFactory().getId() : null).orElse(null))
            .quantity(schedule.getQuantity())
            .status(schedule.getStatus())
            .deliveryDate(schedule.getDeliveryDate())
            .fabricArrivalDate(schedule.getFabricArrivalDate())
            .unitPrice(schedule.getUnitPrice())
            .currency(schedule.getCurrency())
            .totalAmount(schedule.getTotalAmount())
            .items(toScheduleItemDtos(schedule.getItems()))
            .build();
    }

    private List<ProductionScheduleItemDto> toScheduleItemDtos(List<ProductionScheduleItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toScheduleItemDto)
            .collect(Collectors.toList());
    }

    public ProductionScheduleItemDto toScheduleItemDto(ProductionScheduleItem item) {
        if (item == null) {
            return null;
        }
        return ProductionScheduleItemDto.builder()
            .id(item.getId())
            .scheduleId(item.getSchedule() != null ? item.getSchedule().getId() : null)
            .planItemId(item.getPlanItem() != null ? item.getPlanItem().getId() : null)
            .planItem(toPlanItemVo(item.getPlanItem()))
            .salesOrderItemId(item.getSalesOrderItemId())
            .salesOrderItem(salesOrderConverter.toItemVo(item.getSalesOrderItemId()).orElse(null))
            .quantity(item.getQuantity())
            .build();
    }
}
