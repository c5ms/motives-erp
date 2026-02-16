package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkBomGroupDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialSkuConfigDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialConsumptionDto;
import com.motiveschina.erp.application.model.dto.BulkPlanSkuDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.bulk.bom.BulkBomGroup;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialConsumption;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialSkuConfig;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkBomGroupConverter {

    private final MaterialRepository materialRepository;
    private final ModelMapper modelMapper;

    public BulkBomGroupDto toDto(BulkBomGroup bom) {
        return toDto(bom, true);
    }

    public BulkBomGroupDto toDto(BulkBomGroup bom, boolean withDetail) {
        if (bom == null) return null;
        var bomDto = modelMapper.map(bom, BulkBomGroupDto.class)
            .setBomId(bom.getBom() != null ? bom.getBom().getId() : null)
            .setCustomerId(bom.getCustomer() != null ? bom.getCustomer().getId() : null)
            .setSkus(bom.getSkus() != null ? bom.getSkus().stream().map(sku -> modelMapper.map(sku, BulkPlanSkuDto.class)).toList() : null)
            .setMaterialCount(bom.getMaterials() != null ? bom.getMaterials().size() : 0);
        if (withDetail && bom.getMaterials() != null) {
            bomDto.setMaterials(bom.getMaterials().stream().map(this::toBulkMaterialDto).toList());
        }
        return bomDto;
    }

    private BulkMaterialDto toBulkMaterialDto(BulkMaterial material) {
        if (material == null) return null;
        return modelMapper.map(material, BulkMaterialDto.class)
            .setMaterial(toMaterialVo(material.getMaterial()))
            .setSkuConfigs(toSkuConfigDtos(material.getSkuConfigs()))
            .setConsumptions(material.getConsumptions() != null ? material.getConsumptions().stream().map(c -> modelMapper.map(c, BulkMaterialConsumptionDto.class)).toList() : null)
            .setBomId(material.getGroup() != null ? material.getGroup().getId() : null);
    }

    private List<BulkMaterialSkuConfigDto> toSkuConfigDtos(List<BulkMaterialSkuConfig> skuConfigs) {
        if (skuConfigs == null) return null;
        return skuConfigs.stream()
            .map(config -> modelMapper.map(config, BulkMaterialSkuConfigDto.class)
                .setMaterial(Optional.ofNullable(config.getMaterialId()).flatMap(materialRepository::findById).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null)))
            .toList();
    }

    private MaterialVo toMaterialVo(com.motiveschina.erp.domain.sys.material.Material material) {
        if (material == null) return null;
        return modelMapper.map(material, MaterialVo.class);
    }
}
