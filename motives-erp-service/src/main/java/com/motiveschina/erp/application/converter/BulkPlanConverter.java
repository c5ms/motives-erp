package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.domain.plan.bulk.BulkMaterial;
import com.motiveschina.erp.domain.plan.bulk.BulkPlan;
import com.motiveschina.erp.domain.plan.bulk.BulkPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkPlanConverter {

    private final BulkPlanRepository bulkPlanRepository;

    public Optional<BulkPlanDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bulkPlanRepository.findById(id).map(plan -> toDto(plan, true));
    }

    public BulkPlanDto toDto(BulkPlan plan) {
        return toDto(plan, true);
    }

    public BulkPlanDto toSimpleDto(BulkPlan plan) {
        return toDto(plan, false);
    }

    public BulkPlanDto toDto(BulkPlan plan, boolean withDetail) {
        if (plan == null) {
            return null;
        }

        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var bulkMaterialConverter = SpringUtil.getBean(BulkMaterialConverter.class);

        var planDto = BulkPlanDto.builder()
            .id(plan.getId())
            .version(plan.getVersion())
            .no(plan.getNo())
            .customerId(plan.getCustomer().getId())
            .customer(customerConverter.toVo(plan.getCustomer()))
            .styleNo(plan.getStyleNo())
            .name(plan.getName())
            .status(plan.getStatus())
            .budgetStatus(plan.getBudgetStatus())
            .materialPlanStatus(plan.getMaterialPlanStatus())
            .remark(plan.getRemark())
            .configByOrder(plan.isConfigByOrder())
            .configByColor(plan.isConfigByColor())
            .configBySize(plan.isConfigBySize())
            .isConsumptionSeparated(plan.isConsumptionSeparated())
            .materialDemandCount(plan.getMaterials().size())
            .materialCompletedCount((int) plan.getMaterials().stream().filter(BulkMaterial::isCompleted).count())
            .createAt(plan.getCreateAt())
            .updateAt(plan.getUpdateAt())
            .sizes(plan.getSizes() != null ? plan.getSizes().stream()
                .map(size -> BulkPlanSizeDto.builder()
                    .size(size.getSize())
                    .quantity(size.getQuantity())
                    .build())
                .toList() : List.of())
            .colors(plan.getColors() != null ? plan.getColors().stream()
                .map(color -> BulkPlanColorDto.builder()
                    .color(color.getColor())
                    .quantity(color.getQuantity())
                    .build())
                .toList() : List.of())
            .customerOrderNos(plan.getCustomerOrderNos() != null ? plan.getCustomerOrderNos().stream()
                .map(no -> BulkPlanCustomerOrderNoDto.builder()
                    .customerOrderNo(no.getCustomerOrderNo())
                    .quantity(no.getQuantity())
                    .build())
                .toList() : List.of())
            .skus(plan.getSkus().stream()
                .map(sku -> BulkPlanSkuDto.builder()
                    .customerOrderNo(sku.getCustomerOrderNo())
                    .garmentColor(sku.getGarmentColor())
                    .garmentSize(sku.getGarmentSize())
                    .code(sku.getCode())
                    .totalQuantity(sku.getTotalQuantity())
                    .build())
                .toList())
            .build();

        if (withDetail) {
            planDto.setMaterials(
                plan.getMaterials().stream()
                    .map(bulkMaterialConverter::toDto)
                    .toList()
            );
        }

        return planDto;
    }
}
