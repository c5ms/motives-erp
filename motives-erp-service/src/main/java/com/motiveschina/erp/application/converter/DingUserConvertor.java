package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DingUserDto;
import com.motiveschina.erp.application.model.vo.GroupVo;
import com.motiveschina.erp.domain.sys.user.Group;
import com.motiveschina.erp.domain.sys.user.GroupRepository;
import com.motiveschina.erp.domain.sys.user.UserGroup;
import com.motiveschina.erp.domain.sys.user.UserGroupRepository;
import com.motiveschina.erp.domain.sys.user.DingDept;
import com.motiveschina.erp.domain.sys.user.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.DingUser;
import com.motiveschina.erp.domain.sys.user.DingUserRepository;
import com.motiveschina.erp.domain.sys.user.UserRole;
import com.motiveschina.erp.domain.sys.user.UserRoleRepository;
import com.motiveschina.erp.domain.sys.user.UserPurchaseResponsibility;
import com.motiveschina.erp.domain.sys.user.UserPurchaseResponsibilityRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 钉钉用户转换器。
 * 负责将 DingUser 实体转换为 DingUserDto。
 */
@Component
@RequiredArgsConstructor
public class DingUserConvertor {

    private final DingDeptRepository dingDeptRepository;
    private final DingUserRepository dingUserRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserPurchaseResponsibilityRepository userPurchaseResponsibilityRepository;
    private final UserGroupRepository userGroupRepository;
    private final GroupRepository groupRepository;
    private final ModelMapper modelMapper;

    public Optional<DingUserDto> toDto(String userid) {
        if (StringUtils.isBlank(userid)) return Optional.empty();
        return dingUserRepository.findByUserId(userid).map(this::toDto);
    }

    public DingUserDto toDto(DingUser dingUser) {
        if (dingUser == null) return null;
        var dept = dingDeptRepository.findByDeptId(dingUser.getDeptId());
        var userDepts = userGroupRepository.findByUserId(dingUser.getId());

        var groups = userDepts.stream()
            .map(UserGroup::getGroupId)
            .map(groupRepository::findById)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .map(this::toGroupVo)
            .collect(Collectors.toList());

        var groupIds = userDepts.stream()
            .map(UserGroup::getGroupId)
            .collect(Collectors.toList());

        var groupNames = groups.stream()
            .map(GroupVo::getName)
            .collect(Collectors.joining(", "));

        return new DingUserDto()
            .setUserId(dingUser.getUserId())
            .setUnionId(dingUser.getUnionId())
            .setHiredDate(dingUser.getHiredDate())
            .setAvatar(dingUser.getAvatar())
            .setId(dingUser.getId())
            .setJobNumber(dingUser.getJobNumber())
            .setName(dingUser.getName())
            .setEmail(dingUser.getEmail())
            .setMobile(dingUser.getMobile())
            .setDepartmentName(dept.map(DingDept::getName).orElse(null))
            .setPosition(dingUser.getPosition())
            .setActive(dingUser.getActive())
            .setLastLoginTime(dingUser.getLastLoginTime())
            .setRoleIds(userRoleRepository.findByUserId(dingUser.getId()).stream().map(UserRole::getRoleId).toList())
            .setPurchasePositionIds(userPurchaseResponsibilityRepository.findByUserId(dingUser.getId()).stream().map(UserPurchaseResponsibility::getPositionId).toList())
            .setGroupIds(groupIds)
            .setGroups(groups)
            .setGroupNames(groupNames);
    }

    private GroupVo toGroupVo(Group entity) {
        return modelMapper.map(entity, GroupVo.class);
    }
}
