package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.application.common.AppProperties;
import com.motiveschina.erp.application.common.Permissions;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import com.motiveschina.erp.domain.sys.user.permission.RoleRepository;
import com.motiveschina.erp.domain.sys.user.permission.UserRole;
import com.motiveschina.erp.domain.sys.user.permission.UserRoleRepository;
import com.motiveschina.erp.domain.sys.user.position.PurchasePosition;
import com.motiveschina.erp.domain.sys.user.position.PurchasePositionRepository;
import com.motiveschina.erp.domain.sys.user.position.UserPurchaseResponsibility;
import com.motiveschina.erp.domain.sys.user.position.UserPurchaseResponsibilityRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.security.Identification;
import com.motiveschina.erp.framework.security.IdentificationToken;
import com.motiveschina.erp.framework.security.Permission;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 钉钉用户认证提供者。
 * 实现 Spring Security AuthenticationProvider，负责钉钉用户认证。
 * <p>
 * 核心职责：
 * - 验证用户身份
 * - 检查用户是否被禁用
 * - 加载用户权限（通过角色）
 * - 加载用户采购岗位（通过职责分配）
 * - 管理员自动获得所有功能权限和所有采购岗位
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DingUserAuthProvider implements AuthenticationProvider {

    private final DingUserRepository dingUserRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final PurchasePositionRepository purchasePositionRepository;
    private final UserPurchaseResponsibilityRepository userPurchaseResponsibilityRepository;
    private final AppProperties appProperties;

    @Override
    public boolean supports(Class<?> authentication) {
        return IdentificationToken.class.isAssignableFrom(authentication);
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        var token = (IdentificationToken) authentication;
        var identification = (Identification) token.getPrincipal();
        var credential = (String) token.getCredentials();

        var dingUserId = identification.getIdentifier();
        var dingUser = dingUserRepository.findByUserId(dingUserId).orElseThrow(() -> BusinessException.of("用户不存在"));
        AssertionUtils.must(dingUser.getActive(), "用户已禁用，无法登录");

        var isAdmin = isAdmin(dingUser);

        var permissions = loadPermissionsByUser(dingUser, isAdmin);
        var purchasePositions = loadPurchasePositionsByUser(dingUser, isAdmin);

        var currentUser = CurrentUser.builder()
            .dingUser(dingUser)
            .isBizer(false)
            .deptCode("tbd")
            .deptScope(Set.of("tdb"))
            .isAnonymous( false)
            .isAdmin(isAdmin)
            .build();

        for (Long positionId : purchasePositions) {
            currentUser.addPurchasePosition(positionId);
        }

        for (String permission : permissions) {
            currentUser.addPermission(permission);
        }

        return new ErpAuthentication(identification, currentUser, credential);
    }

    /**
     * 加载用户通过角色获得的权限
     * 使用批量查询避免N+1问题
     */
    private Set<String> loadPermissionsByUser(DingUser dingUser, boolean isAdmin) {
        var userRoles = userRoleRepository.findByUserId(dingUser.getId());
        if (userRoles.isEmpty()) {
            return new HashSet<>();
        }
        var roleIds = userRoles.stream().map(UserRole::getRoleId).toList();
        var permissions = roleRepository.findAllById(roleIds).stream()
            .flatMap(r -> (r.getPermissions() != null ? r.getPermissions() : java.util.List.<String>of()).stream())
            .collect(Collectors.toCollection(HashSet::new));
        if (isAdmin) {
            permissions.add("ROLE_admin");
            permissions.addAll(loadAllPrivileges());
            log.info("Admin role and all privileges granted to user: {}", dingUser.getUserId());
        }
        return permissions;
    }

    /**
     * 判断用户是否为管理员
     */
    private boolean isAdmin(DingUser dingUser) {
        return appProperties.getAdmin().containsUserId(dingUser.getUserId())
            || appProperties.getAdmin().containsUserId("any");
    }

    /**
     * 加载所有功能权限（从 Permissions 常量读取）
     */
    private Set<String> loadAllPrivileges() {
        Set<String> allPrivileges = new HashSet<>();
        for (Field field : Permissions.class.getDeclaredFields()) {
            if (field.getType() == Permission.class) {
                try {
                    field.setAccessible(true);
                    Permission p = (Permission) field.get(null);
                    allPrivileges.add(p.getCode());
                } catch (IllegalAccessException e) {
                    log.warn("Failed to read permission: {}", field.getName());
                }
            }
        }
        return allPrivileges;
    }

    /**
     * 加载用户的采购岗位ID列表。
     * - 管理员：自动获得所有岗位
     * - 非管理员：从 UserPurchaseResponsibility 加载已分配的岗位
     */
    private Set<Long> loadPurchasePositionsByUser(DingUser dingUser, boolean isAdmin) {
        if (isAdmin) {
            return purchasePositionRepository.findAll().stream()
                .map(PurchasePosition::getId)
                .collect(Collectors.toSet());
        }
        return userPurchaseResponsibilityRepository.findByUserId(dingUser.getId()).stream()
            .map(UserPurchaseResponsibility::getPositionId)
            .collect(Collectors.toSet());
    }
}
