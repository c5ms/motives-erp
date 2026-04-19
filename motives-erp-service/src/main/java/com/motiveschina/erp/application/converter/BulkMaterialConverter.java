package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkMaterialDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialSkuConfigDto;
import com.motiveschina.erp.application.model.dto.PurchasePositionDto;
import com.motiveschina.erp.application.model.vo.BulkMaterialVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialSkuConfig;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BulkMaterialConverter {

    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialRepository materialRepository;
    private final ModelMapper modelMapper;

    public BulkMaterialDto toDto(BulkMaterial material) {
        if (material == null) return null;
        return modelMapper.map(material, BulkMaterialDto.class)
            .setMaterial(toMaterialVo(material.getMaterial()))
            .setSkuConfigs(toSkuConfigDtos(material.getSkuConfigs()))
            .setBomId(material.getGroup() != null ? material.getGroup().getId() : null)
            .setPurchasePositionId(material.getPurchasePosition() != null ? material.getPurchasePosition().getId() : null)
            .setPurchasePosition(Optional.ofNullable(material.getPurchasePosition())
                .map(r -> modelMapper.map(r, PurchasePositionDto.class))
                .orElse(null));
    }

    public BulkMaterialVo toVo(BulkMaterial material) {
        if (material == null) return null;
        return modelMapper.map(material, BulkMaterialVo.class);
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

    public Optional<BulkMaterialVo> toVo(Long bulkMaterialId) {
        if (bulkMaterialId == null) return Optional.empty();
        return bulkMaterialRepository.findById(bulkMaterialId).map(this::toVo);
    }
}

