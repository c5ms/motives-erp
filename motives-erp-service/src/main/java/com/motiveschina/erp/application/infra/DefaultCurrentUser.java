package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.domain.sys.user.context.CurrentUser;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import lombok.Getter;
import lombok.With;

import java.util.HashSet;
import java.util.Set;

/**
 * 当前用户上下文默认实现。
 * 存储当前登录用户的基本信息、权限列表、采购岗位列表等。
 */
@With
@Getter
public class DefaultCurrentUser implements CurrentUser {

    private final DingUser dingUser;
    private final boolean isAdmin;
    private final boolean isAnonymous;

    private final Set<Long> purchasePositions = new HashSet<>();
    private final Set<String> permissions = new HashSet<>();

    public DefaultCurrentUser(DingUser dingUser, boolean isAdmin, boolean isAnonymous) {
        this.dingUser = dingUser;
        this.isAdmin = isAdmin;
        this.isAnonymous = isAnonymous;
    }

    @Override
    public long getId() {
        return dingUser.getId();
    }

    @Override
    public long getDeptId() {
        return dingUser.getDeptId();
    }

    @Override
    public String getUserId() {
        return dingUser.getUserId();
    }

    @Override
    public String getName() {
        return dingUser.getName();
    }

    @Override
    public boolean isAnonymous() {
        return this.isAnonymous;
    }

    @Override
    public boolean isAdmin() {
        return this.isAdmin;
    }

    @Override
    public DingUser getDingUser() {
        return this.dingUser;
    }

    void addPurchasePosition(Long positionId) {
        purchasePositions.add(positionId);
    }

    void addPermission(String permission) {
        permissions.add(permission);
    }
}