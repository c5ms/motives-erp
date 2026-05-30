package com.motiveschina.erp.application.service;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.motiveschina.erp.application.common.AppProperties;
import com.motiveschina.erp.application.common.Permissions;
import com.motiveschina.erp.application.infra.CurrentUser;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ErpAuthentication;
import com.motiveschina.erp.application.model.vo.SystemGroupInfoVo;
import com.motiveschina.erp.application.service.support.DingUserSyncer;
import com.motiveschina.erp.domain.sys.group.SystemGroup;
import com.motiveschina.erp.domain.sys.group.SystemGroupRepository;
import com.motiveschina.erp.domain.sys.group.UserSystemGroup;
import com.motiveschina.erp.domain.sys.group.UserSystemGroupRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import com.motiveschina.erp.domain.sys.user.permission.RoleRepository;
import com.motiveschina.erp.domain.sys.user.permission.UserRole;
import com.motiveschina.erp.domain.sys.user.permission.UserRoleRepository;
import com.motiveschina.erp.domain.sys.user.position.PurchasePosition;
import com.motiveschina.erp.domain.sys.user.position.PurchasePositionRepository;
import com.motiveschina.erp.domain.sys.user.position.UserPurchaseResponsibility;
import com.motiveschina.erp.domain.sys.user.position.UserPurchaseResponsibilityRepository;
import com.motiveschina.erp.framework.core.Permission;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthService {

    private final DingClient dingClient;
    private final DingUserRepository dingUserRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final PurchasePositionRepository purchasePositionRepository;
    private final UserPurchaseResponsibilityRepository userPurchaseResponsibilityRepository;
    private final AppProperties appProperties;
    private final DingUserSyncer dingUserSyncer;
    private final UserSystemGroupRepository userSystemGroupRepository;
    private final SystemGroupRepository systemGroupRepository;

    @Transactional(rollbackFor = Exception.class)
    public void login(String authCode) throws Exception {
        var token = dingClient.getUserTokenForSso(authCode);
        var ssoUserInfo = dingClient.getUserForSso(token.getAccessToken());
        var unionIdResponse = dingClient.getUserByUnionId(ssoUserInfo.getUnionId());
        var getUserResponse = dingClient.getUserByUserId(unionIdResponse.getUserid());
        var dingUser = dingUserSyncer.syncUser(getUserResponse);
        dingUser.setLastLoginTime(LocalDateTimeUtil.now());
        dingUserRepository.save(dingUser);

        var deptScope = getSystemGroupCodes(dingUser.getId());
        AssertionUtils.must(!deptScope.isEmpty(), "用户未分配系统组织架构，请联系管理员");

        var defaultDeptCode = deptScope.iterator().next();
        createSession(dingUser, deptScope, defaultDeptCode);
    }

    public void switchDept(String deptCode) {
        var currentUser = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
            .map(Authentication::getDetails)
            .filter(CurrentUser.class::isInstance)
            .map(CurrentUser.class::cast)
            .orElse(CurrentUser.anonymous());

        var dingUser = currentUser.getDingUser();

        // 1. 校验系统组织架构身份有效性
        var deptScope = getSystemGroupCodes(dingUser.getId());
        AssertionUtils.must(deptScope.contains(deptCode), "无效的系统组织架构身份");

        createSession(dingUser, deptScope, deptCode);
    }

    public List<SystemGroupInfoVo> getAccessibleSystemGroupList(Long userId) {
        return getSystemGroups(userId);
    }

    public SystemGroupInfoVo getCurrentSystemGroup(Long userId, String deptCode) {
        return getCurrentSystemGroupInfo(userId, deptCode);
    }

    public void logout() {
        SecurityContextHolder.clearContext();
    }

    private void createSession(DingUser dingUser, Set<String> deptScope, String deptCode) {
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
    }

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

    private boolean isAdmin(DingUser dingUser) {
        return appProperties.getAdmin().containsUserId(dingUser.getUserId())
            || appProperties.getAdmin().containsUserId("any");
    }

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

    private Set<String> getSystemGroupCodes(Long userId) {
        var userSystemGroups = userSystemGroupRepository.findByUserId(userId);
        if (userSystemGroups.isEmpty()) {
            return Collections.emptySet();
        }

        return userSystemGroups.stream()
            .map(UserSystemGroup::getSystemGroupId)
            .flatMap(systemGroupId -> systemGroupRepository.findById(systemGroupId).stream())
            .map(SystemGroup::getCode)
            .collect(Collectors.toSet());
    }

    private List<SystemGroupInfoVo> getSystemGroups(Long userId) {
        var userSystemGroups = userSystemGroupRepository.findByUserId(userId);
        if (userSystemGroups.isEmpty()) {
            return Collections.emptyList();
        }

        return userSystemGroups.stream()
            .map(UserSystemGroup::getSystemGroupId)
            .flatMap(systemGroupId -> systemGroupRepository.findById(systemGroupId).stream())
            .map(g -> new SystemGroupInfoVo(g.getCode(), g.getName()))
            .toList();
    }

    private SystemGroupInfoVo getCurrentSystemGroupInfo(Long userId, String deptCode) {
        var groups = getSystemGroups(userId);
        if (groups.isEmpty()) {
            return null;
        }

        if (deptCode == null) {
            return groups.get(0);
        }

        return groups.stream()
            .filter(g -> g.getCode().equals(deptCode))
            .findFirst()
            .orElse(groups.get(0));
    }

}