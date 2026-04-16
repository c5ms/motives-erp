package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.PurchaseRoleDto;
import com.motiveschina.erp.domain.sys.user.PurchaseRole;
import org.springframework.stereotype.Component;

@Component
public class PurchaseRoleConverter {

    public PurchaseRoleDto toDto(PurchaseRole entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, PurchaseRoleDto.class);
        if (entity.getStatus() != null) {
            dto.setStatus(entity.getStatus().name());
        }
        return dto;
    }

    public PurchaseRole toEntity(PurchaseRoleDto dto) {
        if (dto == null) return null;
        var entity = new PurchaseRole();
        entity.setId(dto.getId());
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        return entity;
    }
}
