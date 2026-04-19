package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.AuthedUserDto;
import com.motiveschina.erp.domain.sys.user.identity.DingDept;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import com.motiveschina.erp.domain.sys.user.position.UserPurchaseResponsibility;
import com.motiveschina.erp.domain.sys.user.position.UserPurchaseResponsibilityRepository;
import com.motiveschina.erp.framework.security.UserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 认证用户转换器。
 * 负责将用户数据转换为 AuthedUserDto：
 * - DingUser → AuthedUserDto（基础信息转换）
 * - UserDetails → AuthedUserDto（包含权限信息）
 */
@Component
@RequiredArgsConstructor
public class AuthConverter {

    private final DingDeptRepository dingDeptRepository;
    private final UserPurchaseResponsibilityRepository userPurchaseResponsibilityRepository;
    private final DingUserRepository dingUserRepository;

    /**
     * DingUser 实体转 AuthedUserDto
     */
    public AuthedUserDto toAuthedUserDto(DingUser user) {
        if (user == null) {
            return null;
        }

        var dept = dingDeptRepository.findByDeptId(user.getDeptId());
        var purchasePositions = userPurchaseResponsibilityRepository.findByUserId(user.getId())
            .stream()
            .map(UserPurchaseResponsibility::getPositionId)
            .toList();

        return new AuthedUserDto()
            .setId(user.getId())
            .setAvatar(user.getAvatar())
            .setNick(user.getName())
            .setEmail(user.getEmail())
            .setMobile(user.getMobile())
            .setDepartmentName(dept.map(DingDept::getName).orElse(null))
            .setDepartmentId(dept.map(DingDept::getDeptId).orElse(null))
            .setPurchasePositionIds(purchasePositions);
    }

    /**
     * UserDetails 转 AuthedUserDto
     */
    public AuthedUserDto toAuthedUserDto(UserDetails userDetails) {
        if (userDetails.isAnonymous()) {
            return new AuthedUserDto()
                .setId(-1L)
                .setNick("匿名用户")
                .setPermissions(userDetails.getPermissions())
                .setAnonymous(true);
        }

        var user = dingUserRepository.require(userDetails.getUserId());
        var dto = this.toAuthedUserDto(user);
        dto.setPermissions(userDetails.getPermissions());
        dto.setAnonymous(false);
        return dto;
    }
}