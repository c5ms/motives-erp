package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.framework.core.TraceUser;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;

import java.util.HashSet;
import java.util.Set;

/**
 * 当前用户上下文默认实现。
 * 存储当前登录用户的基本信息、权限列表、采购岗位列表等。
 */
@Getter
@Builder
@RequiredArgsConstructor
public class CurrentUser implements TraceUser {

    private final DingUser dingUser;
    private final boolean isAdmin;
    private final boolean isAnonymous;

    private final boolean isBizer;
    private final Set<String> deptScope;
    private final String deptCode;

    private final Set<Long> purchasePositions = new HashSet<>();
    private final Set<String> permissions = new HashSet<>();

    public static CurrentUser anonymous() {
        var anonymous = CurrentUser.builder()
            .dingUser(
                new DingUser()
                    .setActive(true)
                    .setName("anonymous")
                    .setId(-1L)
                    .setUserId("-1")
                    .setDeptId(-1L)
            )
            .isAdmin(false)
            .isAnonymous(true)
            .isBizer(false)
            .deptScope(null)
            .deptCode(null)
            .build();
        anonymous.addPermission("ROLE_anonymous");
        return anonymous;
    }

    @Override
    public Long getId() {
        return dingUser.getId();
    }


    public Long getDingDeptId() {
        return dingUser.getDeptId();
    }


    public String getDingUserId() {
        return dingUser.getUserId();
    }


    public String getName() {
        return dingUser.getName();
    }


    public Boolean isBizer() {
        throw new UnsupportedOperationException("isBizer is unimplemented.");
    }


    public Set<String> getDeptScope() {
        throw new UnsupportedOperationException("getDeptScope is unimplemented.");
    }


    public String getDeptCode() {
        throw new UnsupportedOperationException("getDeptCode is unimplemented.");
    }


    void addPurchasePosition(Long positionId) {
        purchasePositions.add(positionId);
    }

    void addPermission(String permission) {
        permissions.add(permission);
    }
}
