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

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SystemGroupConverter {

    private final ModelMapper modelMapper;
    private final DingDeptRepository dingDeptRepository;

    public SystemGroupDto toDto(SystemGroup entity) {
        if (entity == null) return null;

        var dto = modelMapper.map(entity, SystemGroupDto.class);
        dto.setDepts(toDingDeptVoList(entity.getDeptIds()));
        return dto;
    }

    public SystemGroupVo toVo(SystemGroup entity) {
        if (entity == null) return null;
        return modelMapper.map(entity, SystemGroupVo.class);
    }

    private List<DingDeptVo> toDingDeptVoList(List<Long> deptIds) {
        if (deptIds == null || deptIds.isEmpty()) return List.of();

        return deptIds.stream()
            .map(dingDeptRepository::findByDeptId)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .map(this::toDingDeptVo)
            .toList();
    }

    private DingDeptVo toDingDeptVo(DingDept dept) {
        return modelMapper.map(dept, DingDeptVo.class);
    }
}
