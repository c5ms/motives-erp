package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.BulkMaterialConsumptionDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialSkuConfigDto;
import com.motiveschina.erp.application.model.vo.BulkMaterialVo;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialSkuConfig;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialConsumption;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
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
            .materialId(material.getMaterial() != null ? material.getMaterial().getId() : null)
            .material(SpringUtil.getBean(MaterialConverter.class).toVo(material.getMaterial()))
            .acquireType(material.getAcquireType())
            .progress(material.getProgress())
            .status(material.getStatus())
            .quotationConsumption(material.getQuotationConsumption())
            .orderConsumption(material.getOrderConsumption())
            .isConsumptionSeparated(material.isConsumptionSeparated())
            .isSkuBased(material.isSkuBased())
            .skuConfigs(toSkuConfigDtos(material.getSkuConfigs()))
            .consumptions(toConsumptionDtos(material.getConsumptions()))
            .customerMaterialCode(material.getCustomerMaterialCode())
            .isCustomerSpecified(material.isCustomerSpecified())
            .bomId(material.getGroup() != null ? material.getGroup().getId() : null)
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
            .quotationConsumption(material.getQuotationConsumption())
            .orderConsumption(material.getOrderConsumption())
            .isConsumptionSeparated(material.isConsumptionSeparated())
            .isSkuBased(material.isSkuBased())
            .build();

    }

    private List<BulkMaterialSkuConfigDto> toSkuConfigDtos(List<BulkMaterialSkuConfig> skuConfigs) {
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
                .orderConsumption(consumption.getOrderConsumption())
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

