package com.motiveschina.erp.application.service;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.motiveschina.erp.application.common.AppProperties;
import com.motiveschina.erp.application.common.Permissions;
import com.motiveschina.erp.application.converter.DeptConverter;
import com.motiveschina.erp.application.infra.CurrentUser;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ErpAuthentication;
import com.motiveschina.erp.application.model.dto.DeptDto;
import com.motiveschina.erp.application.service.support.DingUserSyncer;
import com.motiveschina.erp.domain.sys.user.*;
import com.motiveschina.erp.domain.sys.permission.RoleRepository;
import com.motiveschina.erp.domain.sys.permission.UserRole;
import com.motiveschina.erp.domain.sys.permission.UserRoleRepository;
import com.motiveschina.erp.domain.sys.position.PurchasePosition;
import com.motiveschina.erp.domain.sys.position.PurchasePositionRepository;
import com.motiveschina.erp.domain.sys.position.UserPurchaseResponsibility;
import com.motiveschina.erp.domain.sys.position.UserPurchaseResponsibilityRepository;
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
    private final UserDeptRepository userDeptRepository;
    private final DeptRepository deptRepository;
    private final DeptConverter deptConverter;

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
        var defaultDept = loadDefaultDept(dingUser.getId());
        establishIdentityContext(dingUser, defaultDept);
    }

    /**
     * 切换身份
     * <p>
     * 业务含义：切换一个钉钉用户在 ERP 系统的部门身份，系统重新定义他的身份上下文
     * <p>
     * 业务流程：
     * 1. 加载当前钉钉用户
     * 2. 加载目标部门
     * 3. 重新定义身份上下文
     */
    public DeptDto switchDept(String deptCode) {
        // 1. 加载当前钉钉用户
        var currentUser = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
            .map(Authentication::getDetails)
            .filter(CurrentUser.class::isInstance)
            .map(CurrentUser.class::cast)
            .orElse(CurrentUser.anonymous());
        var dingUser = currentUser.getDingUser();

        // 2. 加载目标部门
        var targetDept = deptRepository.findByCode(deptCode)
            .orElseThrow(() -> new IllegalArgumentException("部门不存在"));

        // 3. 重新定义身份上下文
        establishIdentityContext(dingUser, targetDept);

        return deptConverter.toAuthDto(targetDept);
    }

    /**
     * 列出用户可选择的部门
     */
    public List<DeptDto> listDepts(Long userId) {
        return userDeptRepository.findDeptsByUserId(userId)
            .stream()
            .map(deptConverter::toAuthDto)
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
     * 业务含义：针对某一个钉钉用户，在 ERP 系统中的某个部门，进行认证授权
     * <p>
     * 业务流程：
     * 1. 查询用户身份范围，验证目标部门在范围内
     * 2. 校验用户状态
     * 3. 加载用户权限
     * 4. 加载用户采购岗位
     * 5. 构建身份上下文
     * 6. 设置安全上下文
     */
    private void establishIdentityContext(DingUser dingUser, Dept dept) {
        // 1. 查询用户身份范围，验证目标部门在范围内
        var identityScope = loadIdentityScope(dingUser.getId());
        AssertionUtils.must(identityScope.contains(dept.getCode()), "用户不属于该部门");

        // 2. 校验用户状态
        AssertionUtils.must(dingUser.getActive(), "用户已禁用，无法登录");

        // 3. 判断管理员身份
        var isAdmin = isAdmin(dingUser);

        // 4. 加载用户权限
        var permissions = loadPermissions(dingUser.getId(), isAdmin);

        // 5. 加载用户采购岗位
        var purchasePositions = loadPurchasePositions(dingUser.getId(), isAdmin);

        // 6. 计算数据权限范围
        var dataScope = loadDataScope(dept);

        // 7. 构建身份上下文
        var currentUser = CurrentUser.builder()
            .dingUser(dingUser)
            .isBizer(false)
            .deptCode(dept.getCode())
            .deptScope(dataScope)
            .isAnonymous(false)
            .isAdmin(isAdmin)
            .build();

        for (Long positionId : purchasePositions) {
            currentUser.addPurchasePosition(positionId);
        }

        for (String permission : permissions) {
            currentUser.addPermission(permission);
        }

        // 8. 设置安全上下文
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
     * 加载用户默认部门
     * <p>
     * 规则：按照授权顺序（ID排序），取第一个有效的部门
     */
    private Dept loadDefaultDept(Long userId) {
        var userDepts = userDeptRepository.findByUserId(userId);
        AssertionUtils.must(!userDepts.isEmpty(), "用户未分配部门，请联系管理员");

        var deptId = userDepts.get(0).getDeptId();
        return deptRepository.require(deptId, "部门不存在");
    }

    /**
     * 加载用户身份范围（批量查询）
     */
    private Set<String> loadIdentityScope(Long userId) {
        var userDepts = userDeptRepository.findByUserId(userId);
        if (userDepts.isEmpty()) {
            return Collections.emptySet();
        }

        var deptIds = userDepts.stream()
            .map(UserDept::getDeptId)
            .toList();

        return deptRepository.findAllById(deptIds).stream()
            .map(Dept::getCode)
            .collect(Collectors.toSet());
    }

    /**
     * 加载数据权限范围
     * <p>
     * 规则：职能部门可看所有部门数据，业务部门只能看自己部门数据
     */
    private Set<String> loadDataScope(Dept dept) {
        // 规则：职能部门能看到所有部门数据
        if (dept.getType() == DeptType.FUNCTIONAL) {
            return deptRepository.findAll().stream()
                .map(Dept::getCode)
                .collect(Collectors.toSet());
        }

        // 规则：业务部门只能看自己部门数据
        return Collections.singleton(dept.getCode());
    }

}
