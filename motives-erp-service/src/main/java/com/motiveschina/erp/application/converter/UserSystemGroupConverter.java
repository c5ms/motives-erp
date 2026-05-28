package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.UserSystemGroupDto;
import com.motiveschina.erp.application.model.vo.SystemGroupVo;
import com.motiveschina.erp.domain.sys.group.SystemGroup;
import com.motiveschina.erp.domain.sys.group.SystemGroupRepository;
import com.motiveschina.erp.domain.sys.group.UserSystemGroup;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserSystemGroupConverter {

    private final ModelMapper modelMapper;
    private final SystemGroupRepository systemGroupRepository;

    public UserSystemGroupDto toDto(UserSystemGroup entity) {
        if (entity == null) return null;

        var dto = modelMapper.map(entity, UserSystemGroupDto.class);
        dto.setSystemGroup(toSystemGroupVo(entity.getSystemGroupId()));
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