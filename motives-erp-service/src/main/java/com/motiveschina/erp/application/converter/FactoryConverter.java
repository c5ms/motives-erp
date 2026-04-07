package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.domain.sys.partner.Factory;
import org.springframework.stereotype.Component;

@Component
public class FactoryConverter {

    public FactoryDto toDto(Factory factory) {
        if (factory == null) return null;
        return BeanUtil.copyProperties(factory, FactoryDto.class);
    }

}
