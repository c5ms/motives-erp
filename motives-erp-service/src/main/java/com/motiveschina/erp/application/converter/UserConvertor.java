package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.UserDto;
import com.motiveschina.erp.application.model.vo.DeptVo;
import com.motiveschina.erp.domain.sys.user.Dept;
import com.motiveschina.erp.domain.sys.user.DeptRepository;
import com.motiveschina.erp.domain.sys.user.UserDept;
import com.motiveschina.erp.domain.sys.user.UserDeptRepository;
import com.motiveschina.erp.domain.sys.user.DingDept;
import com.motiveschina.erp.domain.sys.user.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.User;
import com.motiveschina.erp.domain.sys.user.UserRepository;
import com.motiveschina.erp.domain.sys.user.UserRole;
import com.motiveschina.erp.domain.sys.user.UserRoleRepository;
import com.motiveschina.erp.domain.sys.user.PurchaseResponsibility;
import com.motiveschina.erp.domain.sys.user.PurchaseResponsibilityRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 用户转换器。
 * 负责将 User 实体转换为 UserDto。
 */
@Component
@RequiredArgsConstructor
public class UserConvertor {

    private final DingDeptRepository dingDeptRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PurchaseResponsibilityRepository purchaseResponsibilityRepository;
    private final UserDeptRepository userDeptRepository;
    private final DeptRepository deptRepository;
    private final ModelMapper modelMapper;

    public Optional<UserDto> toDto(String userid) {
        if (StringUtils.isBlank(userid)) return Optional.empty();
        return userRepository.findByDingUserId(userid).map(this::toDto);
    }

    public UserDto toDto(User user) {
        if (user == null) return null;
        var dept = dingDeptRepository.findByDeptId(user.getDingDeptId());
        var userDepts = userDeptRepository.findByUserId(user.getId());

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

        return new UserDto()
            .setUserId(user.getDingUserId())
            .setUnionId(user.getDingUnionId())
            .setHiredDate(user.getHiredDate())
            .setAvatar(user.getAvatar())
            .setId(user.getId())
            .setJobNumber(user.getJobNumber())
            .setName(user.getName())
            .setEmail(user.getEmail())
            .setMobile(user.getMobile())
            .setDepartmentName(dept.map(DingDept::getName).orElse(null))
            .setActive(user.getActive())
            .setLastLoginTime(user.getLastLoginTime())
            .setRoleIds(userRoleRepository.findByUserId(user.getId()).stream().map(UserRole::getRoleId).toList())
            .setPurchasePositionIds(purchaseResponsibilityRepository.findByUserId(user.getId()).stream().map(PurchaseResponsibility::getPositionId).toList())
            .setDeptIds(deptIds)
            .setDepts(depts)
            .setDeptNames(deptNames);
    }

    private DeptVo toDeptVo(Dept entity) {
        return modelMapper.map(entity, DeptVo.class);
    }
}