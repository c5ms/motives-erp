package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.GroupDto;
import com.motiveschina.erp.application.model.vo.DingDeptVo;
import com.motiveschina.erp.application.model.vo.GroupVo;
import com.motiveschina.erp.domain.sys.user.Group;
import com.motiveschina.erp.domain.sys.user.DingDept;
import com.motiveschina.erp.domain.sys.user.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.GroupType;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GroupConverter {

    private final ModelMapper modelMapper;
    private final DingDeptRepository dingDeptRepository;

    public GroupDto toDto(Group entity) {
        if (entity == null) return null;

        var dto = modelMapper.map(entity, GroupDto.class);
        dto.setDingDept(toDingDeptVo(entity.getDingDeptId()));
        if (dto.getType() == null) {
            dto.setType(GroupType.FUNCTIONAL);
        }
        return dto;
    }

    public GroupDto toAuthDto(Group entity) {
        if (entity == null) return null;

        var dto = new GroupDto();
        dto.setDeptCode(entity.getDeptCode());
        dto.setName(entity.getName());
        return dto;
    }

    public GroupVo toVo(Group entity) {
        if (entity == null) return null;
        return modelMapper.map(entity, GroupVo.class);
    }

private DingDeptVo toDingDeptVo(Long dingDeptId) {
    if (dingDeptId == null) return null;
    return dingDeptRepository.findById(dingDeptId)
        .map(this::toDingDeptVo)
        .orElse(null);
}

    private DingDeptVo toDingDeptVo(DingDept dept) {
        return modelMapper.map(dept, DingDeptVo.class);
    }
}
