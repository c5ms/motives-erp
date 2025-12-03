package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialColorDto;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialConsumptionDto;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialDto;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialSizeDto;
import com.motiveschina.erp.domain.order.SalesOrderMaterial;
import com.motiveschina.erp.domain.order.SalesOrderMaterialColor;
import com.motiveschina.erp.domain.order.SalesOrderMaterialConsumption;
import com.motiveschina.erp.domain.order.SalesOrderMaterialRepository;
import com.motiveschina.erp.domain.order.SalesOrderMaterialSize;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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

        return SalesOrderMaterialDto.builder()
            .id(material.getId())
            .version(material.getVersion())
            .category(material.getCategory())
            .part(material.getPart())
            .subcategory(material.getSubcategory())
            .materialId(material.getMaterialId())
            .material(SpringUtil.getBean(MaterialConverter.class).toVo(material.getMaterialId()).orElse(null))
            .specification(material.getSpecification())
            .composition(material.getComposition())
            .width(material.getWidth())
            .gramWeight(material.getGramWeight())
            .unit(material.getUnit())
            .acquireType(material.getAcquireType())
            .orderId(material.getOrderId())
            .budgetPrice(material.getBudgetPrice())
            .isOverBudget(material.isOverBudget())
            .remark(material.getRemark())
            .progress(material.getProgress())
            .status(material.getStatus())
            .consumption(material.getConsumption())
            .isColorSeparated(material.isColorSeparated())
            .isSizeSeparated(material.isSizeSeparated())
            .isConsumptionSeparated(material.isConsumptionSeparated())
            .lossRate(material.getLossRate())
            .demandQty(material.getDemandQty())
            .acquiredQty(material.getAcquiredQty())
            .isCompleted(material.isCompleted())
            .sortNum(material.getSortNum())
            .color(material.getColor())
            .size(material.getSize())
            .colors(toColorDtos(material.getColors()))
            .sizes(toSizeDtos(material.getSizes()))
            .consumptions(toConsumptionDtos(material.getConsumptions()))
            .build();
    }

    private List<SalesOrderMaterialColorDto> toColorDtos(List<SalesOrderMaterialColor> colors) {
        if (colors == null) {
            return null;
        }
        return colors.stream()
            .map(color -> SalesOrderMaterialColorDto.builder()
                .garmentColor(color.getGarmentColor())
                .materialColor(color.getMaterialColor())
                .build())
            .collect(Collectors.toList());
    }

    private List<SalesOrderMaterialSizeDto> toSizeDtos(List<SalesOrderMaterialSize> sizes) {
        if (sizes == null) {
            return null;
        }
        return sizes.stream()
            .map(size -> SalesOrderMaterialSizeDto.builder()
                .garmentSize(size.getGarmentSize())
                .materialSize(size.getMaterialSize())
                .build())
            .collect(Collectors.toList());
    }

    private List<SalesOrderMaterialConsumptionDto> toConsumptionDtos(List<SalesOrderMaterialConsumption> consumptions) {
        if (consumptions == null) {
            return null;
        }
        return consumptions.stream()
            .map(consumption -> SalesOrderMaterialConsumptionDto.builder()
                .garmentSize(consumption.getGarmentSize())
                .materialConsumption(consumption.getMaterialConsumption())
                .build())
            .collect(Collectors.toList());
    }
}

