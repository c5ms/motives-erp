package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.SalesOrderPlanDto;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.SalesOrderPlan;
import com.motiveschina.erp.domain.order.SalesOrderPlanRepository;
import com.motiveschina.erp.domain.order.SalesOrderMaterial;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesOrderPlanConverter {

    private final SalesOrderPlanRepository salesOrderPlanRepository;

    public Optional<SalesOrderPlanDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return salesOrderPlanRepository.findById(id).map(this::toDto);
    }

    public SalesOrderPlanDto toDto(SalesOrderPlan plan) {
        if (plan == null) {
            return null;
        }

        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var salesOrderMaterialConverter = SpringUtil.getBean(SalesOrderMaterialConverter.class);
        var progress = plan.getProgress();

        return SalesOrderPlanDto.builder()
            .id(plan.getId())
            .version(plan.getVersion())
            .no(plan.getNo())
            .customerId(plan.getCustomer().getId())
            .customer(customerConverter.toVo(plan.getCustomer()))
            .styleNo(plan.getStyleNo())
            .name(plan.getName())
            .status(plan.getStatus())
            .budgetStatus(progress.getBudgetStatus())
            .materialPlanStatus(progress.getMaterialPlanStatus())
            .productionPlanStatus(progress.getProductionPlanStatus())
            .remark(plan.getRemark())
            .sizes(plan.getSizes())
            .colors(plan.getColors())
            .customerOrderNos(plan.getCustomerOrderNos())
            .materialDemandCount(plan.getMaterials().size())
            .materialCompletedCount((int) plan.getMaterials().stream().filter(SalesOrderMaterial::isCompleted).count())
            .fabrics(
                plan.getMaterials().stream()
                    .filter(material -> material.getCategory() == MaterialCategory.FABRIC)
                    .map(salesOrderMaterialConverter::toDto)
                    .toList()
            )
            .accessories(
                plan.getMaterials().stream()
                    .filter(material -> material.getCategory() == MaterialCategory.ACCESSORY)
                    .map(salesOrderMaterialConverter::toDto)
                    .toList()
            )
            .createAt(plan.getCreateAt())
            .updateAt(plan.getUpdateAt())
            .build();
    }
}
