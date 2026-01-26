package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionPlanDto;
import com.motiveschina.erp.domain.production.plan.ProductionPlan;
import com.motiveschina.erp.domain.production.plan.ProductionPlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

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
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        return ProductionPlanDto.builder()
            .id(plan.getId())
            .version(plan.getVersion())
            .createAt(plan.getCreateAt())
            .updateAt(plan.getUpdateAt())
            .bulkOrderId(plan.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(plan.getBulkOrderId()).orElse(null))
            .customerId(plan.getCustomer() != null ? plan.getCustomer().getId() : null)
            .customer(customerConverter.toVo(plan.getCustomer() != null ? plan.getCustomer().getId() : null).orElse(null))
            .styleNo(plan.getStyleNo())
            .scheduleCompleted(plan.getScheduleCompleted())
            .productionCompleted(plan.getProductionCompleted())
            .demand(plan.getQuantity() != null ? plan.getQuantity().getDemand() : null)
            .scheduled(plan.getQuantity() != null ? plan.getQuantity().getScheduled() : null)
            .produced(plan.getQuantity() != null ? plan.getQuantity().getProduced() : null)
            .totalAmount(plan.getTotalAmount())
            .build();
    }
}
