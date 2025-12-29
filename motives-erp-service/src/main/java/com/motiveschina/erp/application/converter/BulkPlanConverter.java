package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.BulkPlanDto;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.BulkPlan;
import com.motiveschina.erp.domain.order.BulkPlanRepository;
import com.motiveschina.erp.domain.order.BulkMaterial;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
        return bulkPlanRepository.findById(id).map(this::toDto);
    }

    public BulkPlanDto toDto(BulkPlan plan) {
        if (plan == null) {
            return null;
        }

        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var bulkMaterialConverter = SpringUtil.getBean(BulkMaterialConverter.class);
        var progress = plan.getProgress();

        return BulkPlanDto.builder()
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
            .remark(plan.getRemark())
            .sizes(plan.getSizes())
            .colors(plan.getColors())
            .customerOrderNos(plan.getCustomerOrderNos())
            .materialDemandCount(plan.getMaterials().size())
            .materialCompletedCount((int) plan.getMaterials().stream().filter(BulkMaterial::isCompleted).count())
            .fabrics(
                plan.getMaterials().stream()
                    .filter(material -> material.getCategory() == MaterialCategory.FABRIC)
                    .map(bulkMaterialConverter::toDto)
                    .toList()
            )
            .accessories(
                plan.getMaterials().stream()
                    .filter(material -> material.getCategory() == MaterialCategory.ACCESSORY)
                    .map(bulkMaterialConverter::toDto)
                    .toList()
            )
            .createAt(plan.getCreateAt())
            .updateAt(plan.getUpdateAt())
            .build();
    }
}
