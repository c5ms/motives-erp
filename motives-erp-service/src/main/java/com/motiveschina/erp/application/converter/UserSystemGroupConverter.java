package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.UserSystemGroupDto;
import com.motiveschina.erp.application.model.vo.SystemGroupVo;
import com.motiveschina.erp.domain.sys.group.SystemGroup;
import com.motiveschina.erp.domain.sys.group.SystemGroupRepository;
import com.motiveschina.erp.domain.sys.group.UserSystemGroup;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserSystemGroupConverter {

    private final ModelMapper modelMapper;
    private final SystemGroupRepository systemGroupRepository;

    public UserSystemGroupDto toDto(List<UserSystemGroup> entities) {
        if (entities == null || entities.isEmpty()) return null;

        var dto = new UserSystemGroupDto();
        dto.setUserId(entities.get(0).getUserId());
        dto.setValidFrom(entities.get(0).getValidFrom());
        dto.setValidTo(entities.stream()
            .map(UserSystemGroup::getValidTo)
            .filter(java.util.Objects::nonNull)
            .findFirst()
            .orElse(null));
        dto.setSystemGroupIds(entities.stream()
            .map(UserSystemGroup::getSystemGroupId)
            .toList());
        dto.setSystemGroups(entities.stream()
            .map(UserSystemGroup::getSystemGroupId)
            .map(this::toSystemGroupVo)
            .filter(java.util.Objects::nonNull)
            .toList());
        return dto;
    }

    private SystemGroupVo toSystemGroupVo(Long systemGroupId) {
        return Optional.ofNullable(systemGroupId)
            .map(systemGroupRepository::findById)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .map(this::toVo)
            .orElse(null);
    }

    private SystemGroupVo toVo(SystemGroup entity) {
        return modelMapper.map(entity, SystemGroupVo.class);
    }
}