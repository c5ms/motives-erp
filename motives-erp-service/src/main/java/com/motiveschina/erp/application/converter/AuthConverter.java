package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.AuthedUserDto;
import com.motiveschina.erp.domain.sys.user.DingDept;
import com.motiveschina.erp.domain.sys.user.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.DingUser;
import com.motiveschina.erp.domain.sys.user.DingUserPurchaseRole;
import com.motiveschina.erp.domain.sys.user.DingUserPurchaseRoleRepository;
import com.motiveschina.erp.domain.sys.user.DingUserRepository;
import com.motiveschina.erp.framework.security.UserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 认证用户转换器
 * 
 * 负责将用户数据转换为 AuthedUserDto：
 * - DingUser → AuthedUserDto（基础信息转换）
 * - UserDetails → AuthedUserDto（包含权限信息）
 */
@Component
@RequiredArgsConstructor
public class AuthConverter {

    private final DingDeptRepository dingDeptRepository;
    private final DingUserPurchaseRoleRepository dingUserPurchaseRoleRepository;
    private final DingUserRepository dingUserRepository;

    /**
     * DingUser 实体转 AuthedUserDto
     * 
     * @param user 钉钉用户实体
     * @return 认证用户 DTO
     */
    public AuthedUserDto toAuthedUserDto(DingUser user) {
        if (user == null) {
            return null;
        }

        var dept = dingDeptRepository.findByDeptId(user.getDeptId());
        var purchaseRoles = dingUserPurchaseRoleRepository.findByDingUserId(user.getId())
            .stream()
            .map(DingUserPurchaseRole::getPurchaseRoleId)
            .toList();

        return new AuthedUserDto()
            .setId(user.getId())
            .setAvatar(user.getAvatar())
            .setNick(user.getName())
            .setEmail(user.getEmail())
            .setMobile(user.getMobile())
            .setDepartmentName(dept.map(DingDept::getName).orElse(null))
            .setDepartmentId(dept.map(DingDept::getDeptId).orElse(null))
            .setPurchaseRoles(purchaseRoles);
    }

    /**
     * UserDetails 转 AuthedUserDto
     * 
     * @param userDetails 用户详情（来自 framework 层认证结果）
     * @return 认证用户 DTO（包含权限信息）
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