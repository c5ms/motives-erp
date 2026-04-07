package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleUsageDto;
import com.motiveschina.erp.domain.develop.usage.SampleUsage;
import org.springframework.stereotype.Component;

@Component
public class SampleUsageConverter {

    public SampleUsageDto toDto(SampleUsage usage) {
        if (usage == null) return null;
        return BeanUtil.copyProperties(usage, SampleUsageDto.class);
    }

}
