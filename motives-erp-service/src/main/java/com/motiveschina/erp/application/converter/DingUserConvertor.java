package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DingUserDto;
import com.motiveschina.erp.application.model.vo.DeptVo;
import com.motiveschina.erp.domain.sys.user.Dept;
import com.motiveschina.erp.domain.sys.user.DeptRepository;
import com.motiveschina.erp.domain.sys.user.UserDept;
import com.motiveschina.erp.domain.sys.user.UserDeptRepository;
import com.motiveschina.erp.domain.sys.user.DingDept;
import com.motiveschina.erp.domain.sys.user.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.DingUser;
import com.motiveschina.erp.domain.sys.user.DingUserRepository;
import com.motiveschina.erp.domain.sys.permission.UserRole;
import com.motiveschina.erp.domain.sys.permission.UserRoleRepository;
import com.motiveschina.erp.domain.sys.position.UserPurchaseResponsibility;
import com.motiveschina.erp.domain.sys.position.UserPurchaseResponsibilityRepository;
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
    private final UserDeptRepository userDeptRepository;
    private final DeptRepository deptRepository;
    private final ModelMapper modelMapper;

    public Optional<DingUserDto> toDto(String userid) {
        if (StringUtils.isBlank(userid)) return Optional.empty();
        return dingUserRepository.findByUserId(userid).map(this::toDto);
    }

    public DingUserDto toDto(DingUser dingUser) {
        if (dingUser == null) return null;
        var dept = dingDeptRepository.findByDeptId(dingUser.getDeptId());
        var userDepts = userDeptRepository.findByUserId(dingUser.getId());

        var depts = userDepts.stream()
            .map(UserDept::getDeptId)
            .map(deptRepository::findById)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .map(this::toDeptVo)
            .collect(Collectors.toList());

        var deptIds = userDepts.stream()
            .map(UserDept::getDeptId)
            .collect(Collectors.toList());

        var deptNames = depts.stream()
            .map(DeptVo::getName)
            .collect(Collectors.joining(", "));

        var validFrom = userDepts.stream()
            .map(UserDept::getValidFrom)
            .filter(java.util.Objects::nonNull)
            .findFirst()
            .orElse(null);

        var validTo = userDepts.stream()
            .map(UserDept::getValidTo)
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
            .setDeptIds(deptIds)
            .setDepts(depts)
            .setDeptNames(deptNames)
            .setDeptValidFrom(validFrom)
            .setDeptValidTo(validTo);
    }

    private DeptVo toDeptVo(Dept entity) {
        return modelMapper.map(entity, DeptVo.class);
    }
}
