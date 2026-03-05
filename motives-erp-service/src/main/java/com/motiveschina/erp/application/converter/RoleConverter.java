package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.RoleDto;
import com.motiveschina.erp.domain.sys.user.Role;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RoleConverter {

    public RoleDto toDto(Role entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, RoleDto.class);
        dto.setPermissions(entity.getPermissions() == null ? List.of() : new ArrayList<>(entity.getPermissions()));
        return dto;
    }

    public Role toEntity(RoleDto dto) {
        if (dto == null) return null;
        var entity = new Role();
        entity.setId(dto.getId());
        entity.setName(dto.getName());
        entity.setPermissions(dto.getPermissions() == null ? new ArrayList<>() : new ArrayList<>(dto.getPermissions()));
        return entity;
    }
}
