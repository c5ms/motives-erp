package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeptDto;
import com.motiveschina.erp.application.model.vo.DingDeptVo;
import com.motiveschina.erp.application.model.vo.DeptVo;
import com.motiveschina.erp.domain.sys.user.Dept;
import com.motiveschina.erp.domain.sys.user.DingDept;
import com.motiveschina.erp.domain.sys.user.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.DeptType;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeptConverter {

    private final ModelMapper modelMapper;
    private final DingDeptRepository dingDeptRepository;

    public DeptDto toDto(Dept entity) {
        if (entity == null) return null;

        var dto = modelMapper.map(entity, DeptDto.class);
        dto.setDingDept(toDingDeptVo(entity.getDingDeptId()));
        if (dto.getType() == null) {
            dto.setType(DeptType.FUNCTIONAL);
        }
        return dto;
    }

    public DeptDto toAuthDto(Dept entity) {
        if (entity == null) return null;

        var dto = new DeptDto();
        dto.setDeptCode(entity.getDeptCode());
        dto.setName(entity.getName());
        return dto;
    }

    public DeptVo toVo(Dept entity) {
        if (entity == null) return null;
        return modelMapper.map(entity, DeptVo.class);
    }

    private DingDeptVo toDingDeptVo(Long dingDeptId) {
        if (dingDeptId == null) return null;
        return dingDeptRepository.findByDeptId(dingDeptId)
            .map(this::toDingDeptVo)
            .orElse(null);
    }

    private DingDeptVo toDingDeptVo(DingDept dept) {
        return modelMapper.map(dept, DingDeptVo.class);
    }
}