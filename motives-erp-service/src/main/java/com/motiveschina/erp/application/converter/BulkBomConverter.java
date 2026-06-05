package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkBomGroup;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialSkuConfig;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.framework.core.DomainRoot;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BulkBomConverter {

    private final MaterialRepository materialRepository;

    public BulkBomDto toQueryResult(BulkBom bom) {
        if (bom == null) return null;
        var dto = BeanUtil.copyProperties(bom, BulkBomDto.class, BulkBom.Fields.groups);
        fillupIds(bom, dto);
        return dto;
    }

    public BulkBomDto toDto(BulkBom bom) {
        if (bom == null) return null;
        var dto = BeanUtil.copyProperties(bom, BulkBomDto.class, BulkBom.Fields.groups, BulkBom.Fields.images);
        dto.setCustomer(Optional.ofNullable(bom.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setStyleId(bom.getStyle() != null ? bom.getStyle().getId() : null);
        dto.setStyle(Optional.ofNullable(bom.getStyle()).map(s -> BeanUtil.copyProperties(s, com.motiveschina.erp.application.model.vo.StyleVo.class)).orElse(null));
        dto.setGroups(CollectionUtils.emptyIfNull(bom.getGroups()).stream().map(this::toDto).toList());
        dto.setImages(CollectionUtils.emptyIfNull(bom.getImages()).stream()
            .map(f -> BeanUtil.copyProperties(f, SysFileVo.class))
            .toList());
        return dto;
    }

    public BulkBomGroupDto toDto(BulkBomGroup group) {
        if (group == null) return null;
        var dto = BeanUtil.copyProperties(group, BulkBomGroupDto.class, BulkBomGroup.Fields.skus, BulkBomGroup.Fields.materials);
        dto.setBomId(Optional.ofNullable(group.getBom()).map(DomainRoot::getId).orElse(null));
        dto.setCustomerId(Optional.ofNullable(group.getCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setStyleId(group.getStyle() != null ? group.getStyle().getId() : null);
        dto.setStyle(Optional.ofNullable(group.getStyle()).map(s -> BeanUtil.copyProperties(s, com.motiveschina.erp.application.model.vo.StyleVo.class)).orElse(null));
        dto.setSkus(CollectionUtils.emptyIfNull(group.getSkus()).stream().map(sku -> {
                var skuDto = BeanUtil.copyProperties(sku, BulkBomSkuDto.class);
                skuDto.setCode(sku.getCode());
                return skuDto;
            })
            .toList());
        dto.setMaterials(CollectionUtils.emptyIfNull(group.getMaterials()).stream().map(this::toBulkMaterialDto).toList());
        dto.setMaterialCount(dto.getMaterials() != null ? dto.getMaterials().size() : 0);
        return dto;
    }

    private void fillupIds(BulkBom bom, BulkBomDto dto) {
        dto.setCustomerId(Optional.ofNullable(bom.getCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setStyleId(Optional.ofNullable(bom.getStyle()).map(DomainRoot::getId).orElse(null));
    }


    private BulkMaterialDto toBulkMaterialDto(BulkMaterial material) {
        if (material == null) return null;
        var dto = BeanUtil.copyProperties(material, BulkMaterialDto.class);
        dto.setMaterialId(Optional.ofNullable(material.getMaterial()).map(DomainRoot::getId).orElse(null));
        dto.setMaterial(Optional.ofNullable(material.getMaterial()).map(m -> BeanUtil.copyProperties(m, MaterialVo.class)).orElse(null));
        dto.setBomId(Optional.ofNullable(material.getBom()).map(DomainRoot::getId).orElse(null));
        dto.setSkuConfigs(CollectionUtils.emptyIfNull(material.getSkuConfigs()).stream().map(this::toBulkMaterialSkuConfigDto).toList());
        dto.setPurchasePositionId(Optional.ofNullable(material.getPurchasePosition()).map(DomainRoot::getId).orElse(null));
        dto.setPurchasePosition(Optional.ofNullable(material.getPurchasePosition())
            .map(p -> BeanUtil.copyProperties(p, PurchasePositionDto.class))
            .orElse(null));
        return dto;
    }

    private BulkMaterialSkuConfigDto toBulkMaterialSkuConfigDto(BulkMaterialSkuConfig config) {
        if (config == null) return null;
        var dto = BeanUtil.copyProperties(config, BulkMaterialSkuConfigDto.class);
        dto.setMaterial(Optional.ofNullable(config.getMaterialId()).flatMap(materialRepository::findById).map(m -> BeanUtil.copyProperties(m, MaterialVo.class)).orElse(null));
        return dto;
    }
}
