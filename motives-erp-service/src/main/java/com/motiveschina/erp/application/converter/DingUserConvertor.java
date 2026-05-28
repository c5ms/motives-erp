package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DingUserDto;
import com.motiveschina.erp.application.model.vo.SystemGroupVo;
import com.motiveschina.erp.domain.sys.group.SystemGroup;
import com.motiveschina.erp.domain.sys.group.SystemGroupRepository;
import com.motiveschina.erp.domain.sys.group.UserSystemGroup;
import com.motiveschina.erp.domain.sys.group.UserSystemGroupRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingDept;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import com.motiveschina.erp.domain.sys.user.permission.UserRole;
import com.motiveschina.erp.domain.sys.user.permission.UserRoleRepository;
import com.motiveschina.erp.domain.sys.user.position.UserPurchaseResponsibility;
import com.motiveschina.erp.domain.sys.user.position.UserPurchaseResponsibilityRepository;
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
    private final UserSystemGroupRepository userSystemGroupRepository;
    private final SystemGroupRepository systemGroupRepository;
    private final ModelMapper modelMapper;

    public Optional<DingUserDto> toDto(String userid) {
        if (StringUtils.isBlank(userid)) return Optional.empty();
        return dingUserRepository.findByUserId(userid).map(this::toDto);
    }

    public DingUserDto toDto(DingUser dingUser) {
        if (dingUser == null) return null;
        var dept = dingDeptRepository.findByDeptId(dingUser.getDeptId());
        var userSystemGroups = userSystemGroupRepository.findByUserId(dingUser.getId());

        var systemGroups = userSystemGroups.stream()
            .map(UserSystemGroup::getSystemGroupId)
            .map(systemGroupRepository::findById)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .map(this::toSystemGroupVo)
            .collect(Collectors.toList());

        var systemGroupIds = userSystemGroups.stream()
            .map(UserSystemGroup::getSystemGroupId)
            .collect(Collectors.toList());

        var systemGroupNames = systemGroups.stream()
            .map(SystemGroupVo::getName)
            .collect(Collectors.joining(", "));

        var validFrom = userSystemGroups.stream()
            .map(UserSystemGroup::getValidFrom)
            .filter(java.util.Objects::nonNull)
            .findFirst()
            .orElse(null);

        var validTo = userSystemGroups.stream()
            .map(UserSystemGroup::getValidTo)
            .filter(java.util.Objects::nonNull)
            .findFirst()
            .orElse(null);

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
            .setSystemGroupIds(systemGroupIds)
            .setSystemGroups(systemGroups)
            .setSystemGroupNames(systemGroupNames)
            .setSystemGroupValidFrom(validFrom)
            .setSystemGroupValidTo(validTo);
    }

    private SystemGroupVo toSystemGroupVo(SystemGroup entity) {
        return modelMapper.map(entity, SystemGroupVo.class);
    }
}
