package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialRequirementDto;
import com.motiveschina.erp.application.model.vo.MaterialRequirementVo;
import com.motiveschina.erp.domain.plan.material.MaterialRequirement;
import com.motiveschina.erp.domain.plan.material.MaterialRequirementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialRequirementConverter {

    private final MaterialRequirementRepository materialRequirementRepository;

    public Optional<MaterialRequirementDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialRequirementRepository.findById(id).map(this::toDto);
    }

    public Optional<MaterialRequirementVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialRequirementRepository.findById(id).map(this::toVo);
    }

    public MaterialRequirementDto toDto(MaterialRequirement requirement) {
        if (requirement == null) {
            return null;
        }
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        return MaterialRequirementDto.builder()
            .id(requirement.getId())
            .planId(requirement.getPlan() != null ? requirement.getPlan().getId() : null)
            .materialId(requirement.getMaterial() != null ? requirement.getMaterial().getId() : null)
            .materialColor(requirement.getConfig() != null ? requirement.getConfig().getMaterialColor() : null)
            .materialSize(requirement.getConfig() != null ? requirement.getConfig().getMaterialSize() : null)
            .materialConsumption(requirement.getConfig() != null ? requirement.getConfig().getMaterialConsumption() : null)
            .materialLossRate(requirement.getConfig() != null ? requirement.getConfig().getMaterialLossRate() : null)
            .demandQty(requirement.getQuantity() != null ? requirement.getQuantity().getDemandQty() : null)
            .acquiredQty(requirement.getQuantity() != null ? requirement.getQuantity().getAcquiredQty() : null)
            .pendingQty(requirement.getQuantity() != null ? requirement.getQuantity().getPendingQty() : null)
            .status(requirement.getStatus())
            .customerId(requirement.getCustomer() != null ? requirement.getCustomer().getId() : null)
            .styleNo(requirement.getStyleNo())
            .salesOrderId(requirement.getSalesOrderId())
            .salesOrderItemId(requirement.getSalesOrderItemId())
            .salesOrderItem(salesOrderConverter.toItemVo(requirement.getSalesOrderItemId()).orElse(null))
            .build();
    }

    public MaterialRequirementVo toVo(MaterialRequirement requirement) {
        if (requirement == null) {
            return null;
        }
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        return MaterialRequirementVo.builder()
            .id(requirement.getId())
            .planId(requirement.getPlan() != null ? requirement.getPlan().getId() : null)
            .materialId(requirement.getMaterial() != null ? requirement.getMaterial().getId() : null)
            .materialColor(requirement.getConfig() != null ? requirement.getConfig().getMaterialColor() : null)
            .materialSize(requirement.getConfig() != null ? requirement.getConfig().getMaterialSize() : null)
            .materialConsumption(requirement.getConfig() != null ? requirement.getConfig().getMaterialConsumption() : null)
            .materialLossRate(requirement.getConfig() != null ? requirement.getConfig().getMaterialLossRate() : null)
            .demandQty(requirement.getQuantity() != null ? requirement.getQuantity().getDemandQty() : null)
            .acquiredQty(requirement.getQuantity() != null ? requirement.getQuantity().getAcquiredQty() : null)
            .pendingQty(requirement.getQuantity() != null ? requirement.getQuantity().getPendingQty() : null)
            .status(requirement.getStatus())
            .customerId(requirement.getCustomer() != null ? requirement.getCustomer().getId() : null)
            .styleNo(requirement.getStyleNo())
            .salesOrderId(requirement.getSalesOrderId())
            .salesOrderItemId(requirement.getSalesOrderItemId())
            .salesOrderItem(salesOrderConverter.toItemVo(requirement.getSalesOrderItemId()).orElse(null))
            .build();
    }
}

