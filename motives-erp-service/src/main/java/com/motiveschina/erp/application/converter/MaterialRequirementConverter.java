package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialRequirementDto;
import com.motiveschina.erp.application.model.vo.MaterialRequirementVo;
import com.motiveschina.erp.domain.purchase.MaterialRequirement;
import com.motiveschina.erp.domain.purchase.MaterialRequirementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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

    public MaterialRequirementDto toDto(MaterialRequirement requirement) {
        if (requirement == null) {
            return null;
        }

        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);

        return MaterialRequirementDto.builder()
            .id(requirement.getId())
            .order(salesOrderConverter.toVo(requirement.getOrderId()).orElse(null))
            .orderItem(salesOrderConverter.toItemVo(requirement.getOrderItemId()).orElse(null))
            .orderMaterialId(requirement.getOrderMaterialId())
            .material(materialConverter.toVo(requirement.getMaterial() != null ? requirement.getMaterial().getId() : null).orElse(null))
            .materialCategory(requirement.getMaterialCategory())
            .customer(customerConverter.toVo(requirement.getCustomer() != null ? requirement.getCustomer().getId() : null).orElse(null))
            .color(requirement.getColor())
            .size(requirement.getSize())
            .demandQty(requirement.getDemandQty())
            .acquiredQty(requirement.getAcquiredQty())
            .purchasableQty(requirement.getPurchasableQty())
            .status(requirement.getStatus())
            .build();
    }

    public List<MaterialRequirementDto> toDtos(List<MaterialRequirement> requirements) {
        if (requirements == null) {
            return null;
        }
        return requirements.stream()
            .map(this::toDto)
            .collect(Collectors.toList());
    }

    public MaterialRequirementVo toVo(MaterialRequirement requirement) {
        if (requirement == null) {
            return null;
        }

        return MaterialRequirementVo.builder()
            .id(requirement.getId())
            .orderId(requirement.getOrderId())
            .orderItemId(requirement.getOrderItemId())
            .orderMaterialId(requirement.getOrderMaterialId())
            .executionId(requirement.getExecutionId())
            .materialCategory(requirement.getMaterialCategory())
            .styleNo(requirement.getStyleNo())
            .color(requirement.getColor())
            .size(requirement.getSize())
            .demandQty(requirement.getDemandQty())
            .acquiredQty(requirement.getAcquiredQty())
            .purchasableQty(requirement.getPurchasableQty())
            .status(requirement.getStatus())
            .build();
    }
}

