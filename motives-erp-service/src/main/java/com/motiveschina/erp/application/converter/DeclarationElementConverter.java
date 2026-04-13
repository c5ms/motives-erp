package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.DeclarationElementDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.customs.DeclarationElement;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DeclarationElementConverter {

    public DeclarationElementDto toDto(DeclarationElement template) {
        var dto = new DeclarationElementDto();
        dto.setId(template.getId());
        dto.setVersion(template.getVersion());
        dto.setType(template.getType());
        dto.setStyleId(Optional.ofNullable(template.getStyle()).map(AbstractDomainRoot::getId).orElse(null));
        dto.setStyle(Optional.ofNullable(template.getStyle()).map(s -> BeanUtil.copyProperties(s, StyleVo.class)).orElse(null));
        dto.setMaterialId(Optional.ofNullable(template.getMaterial()).map(AbstractDomainRoot::getId).orElse(null));
        dto.setMaterial(Optional.ofNullable(template.getMaterial()).map(m -> BeanUtil.copyProperties(m, MaterialVo.class)).orElse(null));
        dto.setHsCode(template.getHsCode());
        dto.setDeclarationName(template.getDeclarationName());
        dto.setDeclarationElement(template.getDeclarationElement());
        dto.setUnit(template.getUnit());
        dto.setDomesticSource(template.getDomesticSource());
        dto.setRemark(template.getRemark());
        dto.setCreateAt(template.getCreateAt());
        return dto;
    }
}
