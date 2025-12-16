package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionOrderDetailDto;
import com.motiveschina.erp.application.model.dto.ProductionOrderItemDto;
import com.motiveschina.erp.application.model.dto.ProductionPlanDto;
import com.motiveschina.erp.domain.plan.production.ProductionPlan;
import com.motiveschina.erp.domain.plan.production.ProductionPlanRepository;
import com.motiveschina.erp.domain.production.ProductionOrderDetail;
import com.motiveschina.erp.domain.production.ProductionOrderItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionOrderItemConverter {

    private final ProductionPlanRepository productionPlanRepository;

    public ProductionOrderItemDto toDto(ProductionOrderItem item) {
        if (item == null) {
            return null;
        }

        var detailConverter = SpringUtil.getBean(ProductionOrderDetailConverter.class);
        var planConverter = SpringUtil.getBean(ProductionPlanConverter.class);
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);

        Optional<ProductionPlan> planOpt = Optional.empty();
        if (item.getProductionPlanId() != null) {
            planOpt = productionPlanRepository.findById(item.getProductionPlanId());
        }

        return ProductionOrderItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .productionPlanId(item.getProductionPlanId())
            .salesOrderId(item.getSalesOrderId())
            .productionOrderId(item.getProductionOrder() != null ? item.getProductionOrder().getId() : null)
            .productionPlan(planOpt.map(planConverter::toVo).orElse(null))
            .salesOrder(salesOrderConverter.toVo(item.getSalesOrderId()).orElse(null))
            .details(item.getDetails() != null ? item.getDetails().stream().map(detailConverter::toDto).collect(Collectors.toList()) : null)
            .build();
    }
}
