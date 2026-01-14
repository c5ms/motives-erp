package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.BulkMaterialConsumptionDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialSkuConfigDto;
import com.motiveschina.erp.application.model.vo.BulkMaterialVo;
import com.motiveschina.erp.domain.plan.bulk.BulkMaterial;
import com.motiveschina.erp.domain.plan.bulk.BulkMaterialConsumption;
import com.motiveschina.erp.domain.plan.bulk.BulkMaterialRepository;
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
            .materialId(material.getMaterial() != null ? material.getMaterial().getId() : null)
            .material(SpringUtil.getBean(MaterialConverter.class).toVo(material.getMaterial()))
            .acquireType(material.getAcquireType())
            .progress(material.getProgress())
            .status(material.getStatus())
            .consumption(material.getConsumption())
            .isConsumptionSeparated(material.isConsumptionSeparated())
            .isSkuBased(material.isSkuBased())
            .lossRate(material.getLossRate())
            .skuConfigs(toSkuConfigDtos(material.getSkuConfigs()))
            .consumptions(toConsumptionDtos(material.getConsumptions()))
            .build();
    }

    public BulkMaterialVo toVo(BulkMaterial material) {
        if (material == null) {
            return null;
        }
        return BulkMaterialVo.builder()
            .id(material.getId())
            .category(material.getCategory())
            .name(material.getName())
            .part(material.getPart())
            .type(material.getType())
            .materialId(null != material.getMaterial() ? material.getMaterial().getId() : null)
            .status(material.getStatus())
            .consumption(material.getConsumption())
            .isConsumptionSeparated(material.isConsumptionSeparated())
            .isSkuBased(material.isSkuBased())
            .lossRate(material.getLossRate())
            .build();

    }

    private List<BulkMaterialSkuConfigDto> toSkuConfigDtos(List<com.motiveschina.erp.domain.plan.bulk.BulkMaterialSkuConfig> skuConfigs) {
        if (skuConfigs == null) {
            return null;
        }
        return skuConfigs.stream()
            .map(config -> BulkMaterialSkuConfigDto.builder()
                .skuCode(config.getSkuCode())
                .materialId(config.getMaterialId())
                .material(SpringUtil.getBean(MaterialConverter.class).toVo(config.getMaterialId()).orElse(null))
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
        if (null == bulkMaterialId) {
            return Optional.empty();
        }
        return bulkMaterialRepository.findById(bulkMaterialId).map(this::toVo);
    }
}

