package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DingDeptDto;
import com.motiveschina.erp.domain.sys.user.DingDept;
import com.motiveschina.erp.domain.sys.user.DingDeptRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DingDeptConvertor {

    private final DingDeptRepository dingDeptRepository;
    private final ModelMapper modelMapper;

    public DingDeptDto toDto(DingDept dingDept) {
        if (dingDept == null) return null;
        return modelMapper.map(dingDept, DingDeptDto.class);
    }
}
