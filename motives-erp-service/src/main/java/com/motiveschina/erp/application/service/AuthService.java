package com.motiveschina.erp.application.service;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.motiveschina.erp.application.common.AppProperties;
import com.motiveschina.erp.application.common.Permissions;
import com.motiveschina.erp.application.infra.CurrentUser;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ErpAuthentication;
import com.motiveschina.erp.application.model.vo.SystemGroupInfoVo;
import com.motiveschina.erp.application.manager.UserSystemGroupManager;
import com.motiveschina.erp.application.service.support.DingUserSyncer;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import com.motiveschina.erp.domain.sys.user.permission.RoleRepository;
import com.motiveschina.erp.domain.sys.user.permission.UserRole;
import com.motiveschina.erp.domain.sys.user.permission.UserRoleRepository;
import com.motiveschina.erp.domain.sys.user.position.PurchasePosition;
import com.motiveschina.erp.domain.sys.user.position.PurchasePositionRepository;
import com.motiveschina.erp.domain.sys.user.position.UserPurchaseResponsibility;
import com.motiveschina.erp.domain.sys.user.position.UserPurchaseResponsibilityRepository;
import com.motiveschina.erp.framework.security.Permission;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 认证服务（framework 层）
 * <p>
 * 提供登录/登出功能，封装 Spring Security 的 SecurityContext 操作：
 * - login: 认证信息存储到 SecurityContext + 持久化到 Session
 * - logout: 清除 SecurityContext + 持久化空上下文
 * <p>
 * 与 SubjectReader 的关系：
 * - AuthenticationService: 写入安全上下文（登录/登出）
 * - SubjectReader: 读取安全上下文（获取当前用户）
 * <p>
 * 调用方式：注入 Bean
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthService {

    private final DingClient dingClient;
    private final SecurityContextRepository securityContextRepository;
    private final DingUserRepository dingUserRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final PurchasePositionRepository purchasePositionRepository;
    private final UserPurchaseResponsibilityRepository userPurchaseResponsibilityRepository;
    private final AppProperties appProperties;
    private final DingUserSyncer dingUserSyncer;
    private final UserSystemGroupManager userSystemGroupManager;

    @Transactional(rollbackFor = Exception.class)
    public void login(String authCode, HttpServletRequest request, HttpServletResponse response) throws Exception {
        var token = dingClient.getUserTokenForSso(authCode);
        var ssoUserInfo = dingClient.getUserForSso(token.getAccessToken());
        var unionIdResponse = dingClient.getUserByUnionId(ssoUserInfo.getUnionId());
        var getUserResponse = dingClient.getUserByUserId(unionIdResponse.getUserid());
        var dingUser = dingUserSyncer.syncUser(getUserResponse);
        dingUser.setLastLoginTime(LocalDateTimeUtil.now());
        dingUserRepository.save(dingUser);

        var deptScope = userSystemGroupManager.getCodes(dingUser.getId());
        AssertionUtils.must(!deptScope.isEmpty(), "用户未分配系统组织架构，请联系管理员");

        var defaultDeptCode = deptScope.iterator().next();
        createSession(dingUser, deptScope, defaultDeptCode, request, response);
    }


    public void switchDept(String deptCode, HttpServletRequest request, HttpServletResponse response) {
        var currentUser = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
            .map(Authentication::getDetails)
            .filter(CurrentUser.class::isInstance)
            .map(CurrentUser.class::cast)
            .orElse(CurrentUser.anonymous());

        var dingUser = currentUser.getDingUser();

        // 1. 校验系统组织架构身份有效性
        var deptScope = userSystemGroupManager.getCodes(dingUser.getId());
        AssertionUtils.must(deptScope.contains(deptCode), "无效的系统组织架构身份");

        createSession(dingUser, deptScope, deptCode, request, response);
    }

    /**
     * 获取用户可访问的系统组织架构列表
     *
     * @param userId 用户ID
     * @return 系统组织架构信息列表
     */
    public List<SystemGroupInfoVo> getAccessibleSystemGroupList(Long userId) {
        return userSystemGroupManager.getGroups(userId);
    }

    /**
     * 获取用户当前系统组织架构
     *
     * @param userId   用户ID
     * @param deptCode 系统组织架构编号（可选）
     * @return 当前系统组织架构信息
     */
    public SystemGroupInfoVo getCurrentSystemGroup(Long userId, String deptCode) {
        return userSystemGroupManager.getCurrent(userId, deptCode);
    }

    /**
     * 登出：清除认证信息并持久化
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     */
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        SecurityContextHolder.clearContext();
        securityContextRepository.saveContext(SecurityContextHolder.createEmptyContext(), request, response);
    }


    private void createSession(DingUser dingUser, Set<String> deptScope, String deptCode, HttpServletRequest request, HttpServletResponse response) {
        AssertionUtils.must(dingUser.getActive(), "用户已禁用，无法登录");

        var isAdmin = isAdmin(dingUser);

        var permissions = loadPermissionsByUser(dingUser, isAdmin);
        var purchasePositions = loadPurchasePositionsByUser(dingUser, isAdmin);

        var currentUser = CurrentUser.builder()
            .dingUser(dingUser)
            .isBizer(false)
            .deptCode(deptCode)
            .deptScope(deptScope)
            .isAnonymous(false)
            .isAdmin(isAdmin)
            .build();

        for (Long positionId : purchasePositions) {
            currentUser.addPurchasePosition(positionId);
        }

        for (String permission : permissions) {
            currentUser.addPermission(permission);
        }


        var authentication = new ErpAuthentication(currentUser);
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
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
