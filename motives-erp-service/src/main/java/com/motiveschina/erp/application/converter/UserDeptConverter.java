package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.UserDeptDto;
import com.motiveschina.erp.application.model.vo.GroupVo;
import com.motiveschina.erp.domain.sys.user.Group;
import com.motiveschina.erp.domain.sys.user.GroupRepository;
import com.motiveschina.erp.domain.sys.user.UserGroup;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserDeptConverter {

    private final ModelMapper modelMapper;
    private final GroupRepository groupRepository;

    public UserDeptDto toDto(List<UserGroup> entities) {
        if (entities == null || entities.isEmpty()) return null;

        var dto = new UserDeptDto();
        dto.setUserId(entities.get(0).getUserId());
        dto.setGroupIds(entities.stream()
            .map(UserGroup::getGroupId)
            .toList());
        dto.setGroups(entities.stream()
            .map(UserGroup::getGroupId)
            .map(this::toGroupVo)
            .filter(java.util.Objects::nonNull)
            .toList());
        return dto;
    }

    private GroupVo toGroupVo(Long groupId) {
        return Optional.ofNullable(groupId)
            .map(groupRepository::findById)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .map(this::toVo)
            .orElse(null);
    }

    private GroupVo toVo(Group entity) {
        return modelMapper.map(entity, GroupVo.class);
    }
}
