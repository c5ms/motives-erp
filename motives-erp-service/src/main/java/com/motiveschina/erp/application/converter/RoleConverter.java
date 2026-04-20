package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.RoleDto;
import com.motiveschina.erp.domain.sys.user.permission.Role;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 功能角色转换器。
 * 负责将 Role 实体转换为 RoleDto。
 */
@Component
public class RoleConverter {

    public RoleDto toDto(Role entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, RoleDto.class);
        dto.setPermissions(entity.getPermissions() == null ? List.of() : new ArrayList<>(entity.getPermissions()));
        return dto;
    }
}