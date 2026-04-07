package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.domain.sys.material.Material;
import org.springframework.stereotype.Component;

@Component
public class MaterialConverter {

    public MaterialDto toDto(Material material) {
        if (material == null) return null;
        return BeanUtil.copyProperties(material, MaterialDto.class);
    }

}
