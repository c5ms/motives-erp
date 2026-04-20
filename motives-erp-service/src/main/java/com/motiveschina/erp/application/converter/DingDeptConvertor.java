package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DingDeptDto;
import com.motiveschina.erp.domain.sys.user.identity.DingDept;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DingDeptConvertor {

    private final ModelMapper modelMapper;

    public DingDeptDto toDto(DingDept dingDept) {
        if (dingDept == null) return null;
        return modelMapper.map(dingDept, DingDeptDto.class);
    }
}
