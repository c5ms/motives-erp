package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.domain.core.model.PartnerType;
import com.motiveschina.erp.domain.sys.user.User;
import com.motiveschina.erp.framework.core.TraceUser;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * 当前用户上下文默认实现。
 * 存储当前登录用户的基本信息、权限列表、采购岗位列表等。
 */
@Getter
@Builder
@RequiredArgsConstructor
public class CurrentUser implements TraceUser, Serializable {

    private final User user;
    private final boolean isAdmin;
    private final boolean isAnonymous;

    private final boolean isBizer;
    private final Set<String> deptScope;
    private final String deptCode;

    @Builder.Default
    private final boolean isCollaborator = false;
    @Builder.Default
    private final Long collaboratorId = null;
    @Builder.Default
    private final Long partnerId = null;
    @Builder.Default
    private final PartnerType partnerType = null;
    @Builder.Default
    private final String partnerName = null;

    private final Set<Long> purchasePositions = new HashSet<>();
    private final Set<String> permissions = new HashSet<>();
    private final Set<Long> menuIds = new HashSet<>();

    public static CurrentUser anonymous() {
        var anonymous = CurrentUser.builder()
            .user(
                new User()
                    .setActive(true)
                    .setName("anonymous")
                    .setId(-1L)
                    .setDingUserId("-1")
                    .setDingDeptId(-1L)
            )
            .isAdmin(false)
            .isAnonymous(true)
            .isBizer(false)
            .deptScope(new HashSet<>())
            .deptCode("")
            .build();
        anonymous.addPermission("ROLE_anonymous");
        return anonymous;
    }

    @Override
    public Long getId() {
        if (isCollaborator) {
            return collaboratorId;
        }
        return user.getId();
    }


    public Long getDingDeptId() {
        if (isCollaborator) {
            return null;
        }
        return user.getDingDeptId();
    }


    public String getDingUserId() {
        if (isCollaborator) {
            return null;
        }
        return user.getDingUserId();
    }


    public String getName() {
        if (isCollaborator) {
            return partnerName;
        }
        return user.getName();
    }


    public Boolean isBizer() {
        return this.isBizer;
    }


    public  boolean hasPurchasePositionRestriction() {
        return !isAdmin && !isAnonymous;
    }

    public void addPurchasePosition(Long positionId) {
        purchasePositions.add(positionId);
    }

    public void addPermission(String permission) {
        permissions.add(permission);
    }

    public void addMenuId(Long menuId) {
        menuIds.add(menuId);
    }
}
