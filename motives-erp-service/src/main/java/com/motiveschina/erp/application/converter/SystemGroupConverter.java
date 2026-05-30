package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SystemGroupDto;
import com.motiveschina.erp.application.model.vo.DingDeptVo;
import com.motiveschina.erp.application.model.vo.SystemGroupVo;
import com.motiveschina.erp.domain.sys.group.SystemGroup;
import com.motiveschina.erp.domain.sys.user.identity.DingDept;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SystemGroupConverter {

    private final ModelMapper modelMapper;
    private final DingDeptRepository dingDeptRepository;

    public SystemGroupDto toDto(SystemGroup entity) {
        if (entity == null) return null;

        var dto = modelMapper.map(entity, SystemGroupDto.class);
        dto.setDept(toDingDeptVo(entity.getDeptId()));
        return dto;
    }

    public SystemGroupDto toAuthDto(SystemGroup entity) {
        if (entity == null) return null;

        var dto = new SystemGroupDto();
        dto.setCode(entity.getCode());
        dto.setName(entity.getName());
        return dto;
    }

    public SystemGroupVo toVo(SystemGroup entity) {
        if (entity == null) return null;
        return modelMapper.map(entity, SystemGroupVo.class);
    }

    private DingDeptVo toDingDeptVo(Long deptId) {
        if (deptId == null) return null;
        return dingDeptRepository.findByDeptId(deptId)
            .map(this::toDingDeptVo)
            .orElse(null);
    }

    private DingDeptVo toDingDeptVo(DingDept dept) {
        return modelMapper.map(dept, DingDeptVo.class);
    }
}
