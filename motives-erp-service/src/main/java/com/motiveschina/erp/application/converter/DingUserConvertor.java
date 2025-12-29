package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.AuthedUserDto;
import com.motiveschina.erp.application.model.dto.DingUserDto;
import com.motiveschina.erp.domain.common.user.DingDept;
import com.motiveschina.erp.domain.common.user.DingDeptRepository;
import com.motiveschina.erp.domain.common.user.DingUser;
import com.motiveschina.erp.domain.common.user.DingUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DingUserConvertor {

    private final DingDeptRepository dingDeptRepository;
    private final DingUserRepository dingUserRepository;

    public Optional<DingUserDto> toDto(String userid) {
        if (StringUtils.isBlank(userid)) {
            return Optional.empty();
        }
        return dingUserRepository.findByUserId(userid).map(this::toDto);
    }


    public DingUserDto toDto(DingUser dingUser) {
        if (dingUser == null) {
            return null;
        }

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
            .setLevel1Dept(dingUser.getLevel1Dept())
            .setLevel2Dept(dingUser.getLevel2Dept())
            .setLevel3Dept(dingUser.getLevel3Dept())
            .setDeptManager(dingUser.getDeptManager())
            .setDirectSupervisor(dingUser.getDirectSupervisor())
            .setDirectSupervisorId(dingUser.getDirectSupervisorId())
            .setPosition(dingUser.getPosition())
            .setOfficeLocation(dingUser.getOfficeLocation())
            .setRemark(dingUser.getRemark())
            .setAlias(dingUser.getAlias())
            .setActive(dingUser.getActive())
            .setLastLoginTime(dingUser.getLastLoginTime())
            .setRoles(dingUser.getRoles());
    }


    public AuthedUserDto toAuthedUserDto(DingUser user) {
        if (user == null) {
            return null;
        }
        var dept = dingDeptRepository.findByDeptId(user.getDeptId());

        return AuthedUserDto.builder()
            .id(user.getId())
            .avatar(user.getAvatar())
            .nick(user.getName())
            .email(user.getEmail())
            .mobile(user.getMobile())
            .departmentName(dept.map(DingDept::getName).orElse(null))
            .departmentId(dept.map(DingDept::getDeptId).orElse(null))
            .build();
    }
}
