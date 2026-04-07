package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SampleUsageDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.develop.usage.SampleUsage;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SampleUsageConverter {

    private final ModelMapper modelMapper;

    public SampleUsageDto toDto(SampleUsage usage) {
        if (usage == null) return null;
        return modelMapper.map(usage, SampleUsageDto.class);
    }


}
