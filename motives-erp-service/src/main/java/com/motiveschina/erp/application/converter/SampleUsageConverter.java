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
        var dto = modelMapper.map(usage, SampleUsageDto.class);
        if (usage.getCustomer() != null) {
            dto.setCustomerId(usage.getCustomer().getId());
            dto.setCustomer(modelMapper.map(usage.getCustomer(), CustomerVo.class));
        }
        if (usage.getStyle() != null) {
            dto.setStyleId(usage.getStyle().getId());
            dto.setStyle(modelMapper.map(usage.getStyle(), StyleVo.class));
        }
        return dto;
    }


}
