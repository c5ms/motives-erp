package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.AuthedUserDto;
import com.motiveschina.erp.application.model.dto.DingUserDto;
import com.motiveschina.erp.application.model.dto.PurchaseRoleDto;
import com.motiveschina.erp.domain.sys.user.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DingUserConvertor {

    private final DingDeptRepository dingDeptRepository;
    private final DingUserRepository dingUserRepository;
    private final DingUserRoleRepository dingUserRoleRepository;
    private final DingUserPurchaseRoleRepository dingUserPurchaseRoleRepository;
    private final PurchaseRoleRepository purchaseRoleRepository;
    private final ModelMapper modelMapper;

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


    public AuthedUserDto toAuthedUserDto(DingUser user) {
        if (user == null) {
            return null;
        }
        var dept = dingDeptRepository.findByDeptId(user.getDeptId());

        var userPurchaseRoles = dingUserPurchaseRoleRepository.findByDingUserId(user.getId());
        var purchaseRoleIds = userPurchaseRoles.stream()
            .map(DingUserPurchaseRole::getPurchaseRoleId)
            .toList();
        var purchaseRoles = purchaseRoleIds.stream()
            .map(purchaseRoleRepository::findById)
            .filter(Optional::isPresent)
            .map(opt -> modelMapper.map(opt.get(), PurchaseRoleDto.class))
            .toList();

        return new AuthedUserDto()
            .setId(user.getId())
            .setAvatar(user.getAvatar())
            .setNick(user.getName())
            .setEmail(user.getEmail())
            .setMobile(user.getMobile())
            .setDepartmentName(dept.map(DingDept::getName).orElse(null))
            .setDepartmentId(dept.map(DingDept::getDeptId).orElse(null))
            .setPurchaseRoleIds(purchaseRoleIds)
            .setPurchaseRoles(purchaseRoles);
    }
}
