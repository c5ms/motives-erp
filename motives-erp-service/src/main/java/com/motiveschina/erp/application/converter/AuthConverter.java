package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.infra.CurrentUser;
import com.motiveschina.erp.application.model.dto.AuthedUserDto;
import com.motiveschina.erp.domain.sys.user.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 认证转换器。
 * 负责：
 * - User → AuthedUserDto（基础信息转换）
 * - 补充角色、权限、组信息
 */
@Component
@RequiredArgsConstructor
public class AuthConverter {

    private final DingDeptRepository dingDeptRepository;
    private final PurchaseResponsibilityRepository purchaseResponsibilityRepository;
    private final UserRepository userRepository;

    /**
     * User 实体转 AuthedUserDto
     */
    public AuthedUserDto toAuthedUserDto(User user) {
        if (user == null) {
            return null;
        }

        var dept = dingDeptRepository.findByDeptId(user.getDingDeptId());
        var purchasePositions = purchaseResponsibilityRepository.findByUserId(user.getId())
            .stream()
            .map(PurchaseResponsibility::getPositionId)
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
    public AuthedUserDto toAuthedUserDto(CurrentUser userDetails) {
        if (userDetails.isAnonymous()) {
            return new AuthedUserDto()
                .setId(-1L)
                .setNick("匿名用户")
                .setPermissions(userDetails.getPermissions())
                .setDeptCode(userDetails.getDeptCode())
                .setDeptScope(userDetails.getDeptScope())
                .setAnonymous(true);
        }

        if (userDetails.isCollaborator()) {
            return new AuthedUserDto()
                .setId(userDetails.getId())
                .setNick(userDetails.getName())
                .setCollaborator(true)
                .setPartnerId(userDetails.getPartnerId())
                .setPartnerType(userDetails.getPartnerType() != null ? userDetails.getPartnerType().name() : null)
                .setPartnerName(userDetails.getPartnerName())
                .setPermissions(userDetails.getPermissions())
                .setAnonymous(false);
        }

        var user = userRepository.require(userDetails.getId());
        var dto = this.toAuthedUserDto(user);
        dto.setPermissions(userDetails.getPermissions());
        dto.setDeptCode(userDetails.getDeptCode());
        dto.setDeptScope(userDetails.getDeptScope());
        dto.setAnonymous(false);
        return dto;
    }
}
