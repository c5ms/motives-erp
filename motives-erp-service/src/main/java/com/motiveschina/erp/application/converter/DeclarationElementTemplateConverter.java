package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.DeclarationElementTemplateDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.declaration.element.DeclarationElementTemplate;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DeclarationElementTemplateConverter {

    public DeclarationElementTemplateDto toDto(DeclarationElementTemplate template) {
        var dto = new DeclarationElementTemplateDto();
        dto.setId(template.getId());
        dto.setVersion(template.getVersion());
        dto.setType(template.getType());
        dto.setStyleId(Optional.ofNullable(template.getStyle()).map(AbstractDomainRoot::getId).orElse(null));
        dto.setStyle(Optional.ofNullable(template.getStyle()).map(s -> BeanUtil.copyProperties(s, StyleVo.class)).orElse(null));
        dto.setMaterialId(Optional.ofNullable(template.getMaterial()).map(AbstractDomainRoot::getId).orElse(null));
        dto.setMaterial(Optional.ofNullable(template.getMaterial()).map(m -> BeanUtil.copyProperties(m, MaterialVo.class)).orElse(null));
        dto.setHsCode(template.getHsCode());
        dto.setDeclarationName(template.getDeclarationName());
        dto.setStuff(template.getStuff());
        dto.setGoodsSpec(template.getGoodsSpec());
        dto.setGoodsModel(template.getGoodsModel());
        dto.setGoodsBrand(template.getGoodsBrand());
        dto.setUnit(template.getUnit());
        dto.setDomesticSource(template.getDomesticSource());
        dto.setRemark(template.getRemark());
        dto.setCreateAt(template.getCreateAt());
        return dto;
    }
}
