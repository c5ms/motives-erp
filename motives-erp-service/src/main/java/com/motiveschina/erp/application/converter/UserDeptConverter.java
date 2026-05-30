package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.UserDeptDto;
import com.motiveschina.erp.application.model.vo.DeptVo;
import com.motiveschina.erp.domain.sys.user.Dept;
import com.motiveschina.erp.domain.sys.user.DeptRepository;
import com.motiveschina.erp.domain.sys.user.UserDept;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserDeptConverter {

    private final ModelMapper modelMapper;
    private final DeptRepository deptRepository;

    public UserDeptDto toDto(List<UserDept> entities) {
        if (entities == null || entities.isEmpty()) return null;

        var dto = new UserDeptDto();
        dto.setUserId(entities.get(0).getUserId());
        dto.setValidFrom(entities.get(0).getValidFrom());
        dto.setValidTo(entities.stream()
            .map(UserDept::getValidTo)
            .filter(java.util.Objects::nonNull)
            .findFirst()
            .orElse(null));
        dto.setDeptIds(entities.stream()
            .map(UserDept::getDeptId)
            .toList());
        dto.setDepts(entities.stream()
            .map(UserDept::getDeptId)
            .map(this::toDeptVo)
            .filter(java.util.Objects::nonNull)
            .toList());
        return dto;
    }

    private DeptVo toDeptVo(Long deptId) {
        return Optional.ofNullable(deptId)
            .map(deptRepository::findById)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .map(this::toVo)
            .orElse(null);
    }

    private DeptVo toVo(Dept entity) {
        return modelMapper.map(entity, DeptVo.class);
    }
}
