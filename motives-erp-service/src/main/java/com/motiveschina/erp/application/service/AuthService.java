package com.motiveschina.erp.application.service;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.motiveschina.erp.application.common.AppProperties;
import com.motiveschina.erp.application.common.Permissions;
import com.motiveschina.erp.application.converter.SystemGroupConverter;
import com.motiveschina.erp.application.infra.CurrentUser;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ErpAuthentication;
import com.motiveschina.erp.application.model.dto.SystemGroupDto;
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
import java.util.Comparator;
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
    private final SystemGroupConverter systemGroupConverter;

    /**
     * 钉钉登录
     * <p>
     * 业务含义：钉钉用户首次进入系统，建立默认身份上下文
     * <p>
     * 业务流程：
     * 1. 钉钉认证获取用户信息
     * 2. 同步用户数据
     * 3. 校验用户身份范围
     * 4. 建立默认身份上下文
     */
    @Transactional(rollbackFor = Exception.class)
    public void login(String authCode) throws Exception {
        // 1. 钉钉认证获取用户信息
        var token = dingClient.getUserTokenForSso(authCode);
        var ssoUserInfo = dingClient.getUserForSso(token.getAccessToken());
        var unionIdResponse = dingClient.getUserByUnionId(ssoUserInfo.getUnionId());
        var getUserResponse = dingClient.getUserByUserId(unionIdResponse.getUserid());

        // 2. 同步用户数据
        var dingUser = dingUserSyncer.syncUser(getUserResponse);
        dingUser.setLastLoginTime(LocalDateTimeUtil.now());
        dingUserRepository.save(dingUser);

        // 3. 建立默认身份上下文
        var defaultSystemGroup = loadDefaultSystemGroup(dingUser.getId());
        establishIdentityContext(dingUser, defaultSystemGroup);
    }

    /**
     * 切换身份
     * <p>
     * 业务含义：切换一个钉钉用户在 ERP 系统的 SystemGroup 身份，系统重新定义他的身份上下文
     * <p>
     * 业务流程：
     * 1. 加载当前钉钉用户
     * 2. 加载目标系统组织架构
     * 3. 重新定义身份上下文
     */
    public SystemGroupDto switchSystemGroup(String systemGroupCode) {
        // 1. 加载当前钉钉用户
        var currentUser = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
            .map(Authentication::getDetails)
            .filter(CurrentUser.class::isInstance)
            .map(CurrentUser.class::cast)
            .orElse(CurrentUser.anonymous());
        var dingUser = currentUser.getDingUser();

        // 2. 加载目标系统组织架构
        var targetSystemGroup = systemGroupRepository.findByCode(systemGroupCode)
            .orElseThrow(() -> new IllegalArgumentException("系统组织架构不存在"));

        // 3. 重新定义身份上下文
        establishIdentityContext(dingUser, targetSystemGroup);

        return systemGroupConverter.toAuthDto(targetSystemGroup);
    }

    /**
     * 列出用户可选择的系统组织架构
     */
    public List<SystemGroupDto> listSystemGroups(Long userId) {
        return userSystemGroupRepository.findSystemGroupsByUserId(userId)
            .stream()
            .map(systemGroupConverter::toAuthDto)
            .toList();
    }

    /**
     * 登出：清除身份上下文
     */
    public void logout() {
        SecurityContextHolder.clearContext();
    }

    /**
     * 建立身份上下文
     * <p>
     * 业务含义：针对某一个钉钉用户，在 ERP 系统中的某个 SystemGroup，进行认证授权
     * <p>
     * 业务流程：
     * 1. 查询用户身份范围，验证目标 SystemGroup 在范围内
     * 2. 校验用户状态
     * 3. 加载用户权限
     * 4. 加载用户采购岗位
     * 5. 构建身份上下文
     * 6. 设置安全上下文
     */
    private void establishIdentityContext(DingUser dingUser, SystemGroup systemGroup) {
        // 1. 查询用户身份范围，验证目标 SystemGroup 在范围内
        var identityScope = loadIdentityScope(dingUser.getId());
        AssertionUtils.must(identityScope.contains(systemGroup.getCode()), "用户不属于该系统组织架构");

        // 2. 校验用户状态
        AssertionUtils.must(dingUser.getActive(), "用户已禁用，无法登录");

        // 3. 判断管理员身份
        var isAdmin = isAdmin(dingUser);

        // 4. 加载用户权限
        var permissions = loadPermissions(dingUser.getId(), isAdmin);

        // 5. 加载用户采购岗位
        var purchasePositions = loadPurchasePositions(dingUser.getId(), isAdmin);

        // 6. 构建身份上下文
        var currentUser = CurrentUser.builder()
            .dingUser(dingUser)
            .isBizer(false)
            .deptCode(systemGroup.getCode())
            .deptScope(identityScope)
            .isAnonymous(false)
            .isAdmin(isAdmin)
            .build();

        for (Long positionId : purchasePositions) {
            currentUser.addPurchasePosition(positionId);
        }

        for (String permission : permissions) {
            currentUser.addPermission(permission);
        }

        // 7. 设置安全上下文
        var authentication = new ErpAuthentication(currentUser);
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    /**
     * 加载用户权限
     * <p>
     * 规则：管理员获得所有权限，普通用户按角色分配权限
     */
    private Set<String> loadPermissions(Long userId, boolean isAdmin) {
        var userRoles = userRoleRepository.findByUserId(userId);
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
            log.info("Admin role and all privileges granted to user: {}", userId);
        }

        return permissions;
    }

    /**
     * 判断管理员身份
     * <p>
     * 规则：配置文件指定或任意用户
     */
    private boolean isAdmin(DingUser dingUser) {
        return appProperties.getAdmin().containsUserId(dingUser.getUserId())
            || appProperties.getAdmin().containsUserId("any");
    }

    /**
     * 加载所有权限（从 Permissions 常量读取）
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
     * 加载用户采购岗位
     * <p>
     * 规则：管理员获得所有岗位，普通用户按分配获得岗位
     */
    private Set<Long> loadPurchasePositions(Long userId, boolean isAdmin) {
        if (isAdmin) {
            return purchasePositionRepository.findAll().stream()
                .map(PurchasePosition::getId)
                .collect(Collectors.toSet());
        }
        return userPurchaseResponsibilityRepository.findByUserId(userId).stream()
            .map(UserPurchaseResponsibility::getPositionId)
            .collect(Collectors.toSet());
    }

    /**
     * 加载用户默认系统组织架构
     * <p>
     * 规则：按照授权顺序（ID排序），取第一个有效的 SystemGroup
     */
    private SystemGroup loadDefaultSystemGroup(Long userId) {
        var userSystemGroups = userSystemGroupRepository.findByUserId(userId);
        AssertionUtils.must(!userSystemGroups.isEmpty(), "用户未分配系统组织架构，请联系管理员");

        var systemGroupId = userSystemGroups.get(0).getSystemGroupId();
        return systemGroupRepository.require(systemGroupId, "系统组织架构不存在");
    }

    /**
     * 加载用户身份范围（批量查询）
     */
    private Set<String> loadIdentityScope(Long userId) {
        var userSystemGroups = userSystemGroupRepository.findByUserId(userId);
        if (userSystemGroups.isEmpty()) {
            return Collections.emptySet();
        }

        var systemGroupIds = userSystemGroups.stream()
            .map(UserSystemGroup::getSystemGroupId)
            .toList();

        return systemGroupRepository.findAllById(systemGroupIds).stream()
            .map(SystemGroup::getCode)
            .collect(Collectors.toSet());
    }

}
