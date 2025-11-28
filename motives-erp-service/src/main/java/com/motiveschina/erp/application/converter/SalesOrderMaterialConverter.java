package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialDto;
import com.motiveschina.erp.domain.order.SalesOrderMaterial;
import com.motiveschina.erp.domain.order.SalesOrderMaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesOrderMaterialConverter {

    private final SalesOrderMaterialRepository salesOrderMaterialRepository;

    public Optional<SalesOrderMaterialDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return salesOrderMaterialRepository.findById(id).map(this::toDto);
    }

    public SalesOrderMaterialDto toDto(SalesOrderMaterial material) {
        if (material == null) {
            return null;
        }

        com.motiveschina.erp.application.model.vo.MaterialVo materialVo = null;
        if (material.getMaterialId() != null && !material.getMaterialId().isEmpty()) {
            try {
                Long materialId = Long.parseLong(material.getMaterialId());
                materialVo = SpringUtil.getBean(MaterialConverter.class).toVo(materialId).orElse(null);
            } catch (NumberFormatException e) {
            }
        }

        return SalesOrderMaterialDto.builder()
            .id(material.getId())
            .version(material.getVersion())
            .category(material.getCategory())
            .part(material.getPart())
            .subcategory(material.getSubcategory())
            .materialId(material.getMaterialId())
            .material(materialVo)
            .specification(material.getSpecification())
            .composition(material.getComposition())
            .width(material.getWidth())
            .gramWeight(material.getGramWeight())
            .unit(material.getUnit())
            .acquireType(material.getAcquireType())
            .orderId(material.getOrderId())
            .budgetPrice(material.getBudgetPrice())
            .isOverBudget(material.getIsOverBudget())
            .remark(material.getRemark())
            .progress(material.getProgress())
            .status(material.getStatus())
            .consumption(material.getConsumption())
            .isColorSeparated(material.getIsColorSeparated())
            .isSizeSeparated(material.getIsSizeSeparated())
            .isConsumptionSeparated(material.getIsConsumptionSeparated())
            .lossRate(material.getLossRate())
            .demandQty(material.getDemandQty())
            .sortNum(material.getSortNum())
            .colors(material.getColors())
            .sizes(material.getSizes())
            .consumptions(material.getConsumptions())
            .build();
    }
}

