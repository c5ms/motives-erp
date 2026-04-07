package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialTypeDto;
import com.motiveschina.erp.domain.sys.material.MaterialType;
import org.springframework.stereotype.Component;

@Component
public class MaterialTypeConverter {

    public MaterialTypeDto toDto(MaterialType materialType) {
        if (materialType == null) return null;
        return BeanUtil.copyProperties(materialType, MaterialTypeDto.class);
    }
}
