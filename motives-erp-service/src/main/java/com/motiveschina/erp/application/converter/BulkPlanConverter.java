package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.domain.bulk.bom.BulkPlan;
import com.motiveschina.erp.domain.bulk.bom.BulkPlanRepository;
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
        var bulkBomConverter = SpringUtil.getBean(BulkBomConverter.class);

        var planDto = BulkPlanDto.builder()
            .id(plan.getId())
            .version(plan.getVersion())
            .no(plan.getNo())
            .customerId(plan.getCustomer().getId())
            .customer(customerConverter.toVo(plan.getCustomer()))
            .styleNo(plan.getStyleNo())
            .name(plan.getName())
            .status(plan.getStatus())
            .materialPlanStatus(plan.getMaterialPlanStatus())
            .remark(plan.getRemark())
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
            .boms(plan.getBoms().stream()
                .map(bom -> bulkBomConverter.toDto(bom, withDetail))
                .toList())
            .build();

        return planDto;
    }
}
