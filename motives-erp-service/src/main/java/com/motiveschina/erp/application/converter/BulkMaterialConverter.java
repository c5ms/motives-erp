package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.BomMaterialColorDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialConsumptionDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialSizeDto;
import com.motiveschina.erp.application.model.vo.BulkMaterialVo;
import com.motiveschina.erp.domain.order.BulkMaterial;
import com.motiveschina.erp.domain.order.BulkMaterialColor;
import com.motiveschina.erp.domain.order.BulkMaterialConsumption;
import com.motiveschina.erp.domain.order.BulkMaterialRepository;
import com.motiveschina.erp.domain.order.BulkMaterialSize;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkMaterialConverter {

    private final BulkMaterialRepository bulkMaterialRepository;

    public Optional<BulkMaterialDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bulkMaterialRepository.findById(id).map(this::toDto);
    }

    public BulkMaterialDto toDto(BulkMaterial material) {
        if (material == null) {
            return null;
        }

        return BulkMaterialDto.builder()
            .id(material.getId())
            .version(material.getVersion())
            .category(material.getCategory())
            .name(material.getName())
            .part(material.getPart())
            .type(material.getType())
            .materialId(material.getMaterial().getId())
            .material(SpringUtil.getBean(MaterialConverter.class).toVo(material.getMaterial()))
            .acquireType(material.getAcquireType())
            .progress(material.getProgress())
            .status(material.getStatus())
            .consumption(material.getConsumption())
            .isColorSeparated(material.isColorSeparated())
            .isSizeSeparated(material.isSizeSeparated())
            .isConsumptionSeparated(material.isConsumptionSeparated())
            .lossRate(material.getLossRate())
            .color(material.getColor())
            .size(material.getSize())
            .colors(toColorDtos(material.getColors()))
            .sizes(toSizeDtos(material.getSizes()))
            .consumptions(toConsumptionDtos(material.getConsumptions()))
            .build();
    }

    public BulkMaterialVo toVo(BulkMaterial material){
        if (material == null) {
            return null;
        }
        return BulkMaterialVo.builder()
            .id(material.getId())
            .category(material.getCategory())
            .name(material.getName())
            .part(material.getPart())
            .type(material.getType())
            .materialId(material.getMaterial().getId())
            .status(material.getStatus())
            .consumption(material.getConsumption())
            .isColorSeparated(material.isColorSeparated())
            .isSizeSeparated(material.isSizeSeparated())
            .isConsumptionSeparated(material.isConsumptionSeparated())
            .lossRate(material.getLossRate())
            .color(material.getColor())
            .size(material.getSize())
//            .colors(toColorDtos(material.getColors()))
//            .sizes(toSizeDtos(material.getSizes()))
//            .consumptions(toConsumptionDtos(material.getConsumptions()))
            .build();

    }

    private List<BomMaterialColorDto> toColorDtos(List<BulkMaterialColor> colors) {
        if (colors == null) {
            return null;
        }
        return colors.stream()
            .map(color -> BomMaterialColorDto.builder()
                .garmentColor(color.getGarmentColor())
                .materialColor(color.getMaterialColor())
                .build())
            .collect(Collectors.toList());
    }

    private List<BulkMaterialSizeDto> toSizeDtos(List<BulkMaterialSize> sizes) {
        if (sizes == null) {
            return null;
        }
        return sizes.stream()
            .map(size -> BulkMaterialSizeDto.builder()
                .garmentSize(size.getGarmentSize())
                .materialSize(size.getMaterialSize())
                .build())
            .collect(Collectors.toList());
    }

    private List<BulkMaterialConsumptionDto> toConsumptionDtos(List<BulkMaterialConsumption> consumptions) {
        if (consumptions == null) {
            return null;
        }
        return consumptions.stream()
            .map(consumption -> BulkMaterialConsumptionDto.builder()
                .garmentSize(consumption.getGarmentSize())
                .materialConsumption(consumption.getMaterialConsumption())
                .build())
            .collect(Collectors.toList());
    }

    public Optional<BulkMaterialVo> toVo(Long bulkMaterialId) {
        return bulkMaterialRepository.findById(bulkMaterialId).map(this::toVo);
    }
}

