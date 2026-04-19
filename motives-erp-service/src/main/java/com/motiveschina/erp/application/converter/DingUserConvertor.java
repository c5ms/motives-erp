package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DingUserDto;
import com.motiveschina.erp.domain.sys.user.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DingUserConvertor {

    private final DingDeptRepository dingDeptRepository;
    private final DingUserRepository dingUserRepository;
    private final DingUserRoleRepository dingUserRoleRepository;
    private final DingUserPurchaseRoleRepository dingUserPurchaseRoleRepository;

    public Optional<DingUserDto> toDto(String userid) {
        if (StringUtils.isBlank(userid)) return Optional.empty();
        return dingUserRepository.findByUserId(userid).map(this::toDto);
    }

    public DingUserDto toDto(DingUser dingUser) {
        if (dingUser == null) return null;
        var dept = dingDeptRepository.findByDeptId(dingUser.getDeptId());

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
            .setRoleIds(dingUserRoleRepository.findByDingUserId(dingUser.getId()).stream().map(com.motiveschina.erp.domain.sys.user.DingUserRole::getRoleId).toList())
            .setPurchaseRoleIds(dingUserPurchaseRoleRepository.findByDingUserId(dingUser.getId()).stream().map(DingUserPurchaseRole::getPurchaseRoleId).toList());
    }

}
