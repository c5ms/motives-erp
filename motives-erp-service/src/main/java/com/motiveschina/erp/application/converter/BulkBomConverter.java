package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.BulkBomColorDto;
import com.motiveschina.erp.application.model.dto.BulkBomCustomerOrderNoDto;
import com.motiveschina.erp.application.model.dto.BulkBomDto;
import com.motiveschina.erp.application.model.dto.BulkBomSizeDto;
import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkBomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkBomConverter {

    private final BulkBomRepository bulkPlanRepository;

    public Optional<BulkBomDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bulkPlanRepository.findById(id).map(plan -> toDto(plan, true));
    }

    public BulkBomDto toDto(BulkBom plan) {
        return toDto(plan, true);
    }

    public BulkBomDto toSimpleDto(BulkBom plan) {
        return toDto(plan, false);
    }

    public BulkBomDto toDto(BulkBom plan, boolean withDetail) {
        if (plan == null) {
            return null;
        }

        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var bulkBomConverter = SpringUtil.getBean(BulkBomGroupConverter.class);

        var planDto = BulkBomDto.builder()
            .id(plan.getId())
            .version(plan.getVersion())
            .no(plan.getNo())
            .customerId(plan.getCustomer().getId())
            .customer(customerConverter.toVo(plan.getCustomer()))
            .styleNo(plan.getStyleNo())
            .status(plan.getStatus())
            .remark(plan.getRemark())
            .demandQty(plan.getDemandQty())
            .completedQty(plan.getCompletedQty())
            .createAt(plan.getCreateAt())
            .updateAt(plan.getUpdateAt())
            .sizes(plan.getSizes() != null ? plan.getSizes().stream()
                .map(size -> BulkBomSizeDto.builder()
                    .size(size.getSize())
                    .quantity(size.getQuantity())
                    .build())
                .toList() : List.of())
            .colors(plan.getColors() != null ? plan.getColors().stream()
                .map(color -> BulkBomColorDto.builder()
                    .color(color.getColor())
                    .quantity(color.getQuantity())
                    .build())
                .toList() : List.of())
            .customerOrderNos(plan.getCustomerOrderNos() != null ? plan.getCustomerOrderNos().stream()
                .map(no -> BulkBomCustomerOrderNoDto.builder()
                    .customerOrderNo(no.getCustomerOrderNo())
                    .quantity(no.getQuantity())
                    .build())
                .toList() : List.of())
            .groups(plan.getGroups().stream()
                .map(bom -> bulkBomConverter.toDto(bom, withDetail))
                .toList())
            .build();

        return planDto;
    }
}
