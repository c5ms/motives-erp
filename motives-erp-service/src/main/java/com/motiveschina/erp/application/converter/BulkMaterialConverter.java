package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.model.dto.BulkMaterialDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialSkuConfigDto;
import com.motiveschina.erp.application.model.vo.BulkMaterialVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialSkuConfig;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BulkMaterialConverter {

    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialRepository materialRepository;

    public BulkMaterialDto toDto(BulkMaterial material) {
        if (material == null) return null;
        var dto = BeanUtil.copyProperties(material, BulkMaterialDto.class);
        dto.setMaterial(toMaterialVo(material.getMaterial()));
        dto.setSkuConfigs(toSkuConfigDtos(material.getSkuConfigs()));
        dto.setBomId(material.getGroup() != null ? material.getGroup().getId() : null);
        return dto;
    }

    public BulkMaterialVo toVo(BulkMaterial material) {
        if (material == null) return null;
        return BeanUtil.copyProperties(material, BulkMaterialVo.class);
    }

    private List<BulkMaterialSkuConfigDto> toSkuConfigDtos(List<BulkMaterialSkuConfig> skuConfigs) {
        if (skuConfigs == null) return null;
        return skuConfigs.stream()
            .map(config -> {
                var configDto = BeanUtil.copyProperties(config, BulkMaterialSkuConfigDto.class);
                configDto.setMaterial(Optional.ofNullable(config.getMaterialId())
                    .flatMap(materialRepository::findById)
                    .map(m -> BeanUtil.copyProperties(m, MaterialVo.class))
                    .orElse(null));
                return configDto;
            })
            .toList();
    }

    private MaterialVo toMaterialVo(com.motiveschina.erp.domain.sys.material.Material material) {
        if (material == null) return null;
        return BeanUtil.copyProperties(material, MaterialVo.class);
    }

    public Optional<BulkMaterialVo> toVo(Long bulkMaterialId) {
        if (bulkMaterialId == null) return Optional.empty();
        return bulkMaterialRepository.findById(bulkMaterialId).map(this::toVo);
    }
}
