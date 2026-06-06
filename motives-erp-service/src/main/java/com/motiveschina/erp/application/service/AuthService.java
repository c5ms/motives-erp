package com.motiveschina.erp.application.service;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.motiveschina.erp.application.common.AppProperties;
import com.motiveschina.erp.application.common.Permissions;
import com.motiveschina.erp.application.converter.DeptConverter;
import com.motiveschina.erp.application.infra.CurrentUser;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ErpAuthentication;
import com.motiveschina.erp.application.model.dto.DeptDto;
import com.motiveschina.erp.application.model.dto.MenuDto;
import com.motiveschina.erp.application.service.support.UserSyncer;
import com.motiveschina.erp.domain.core.model.PartnerType;
import com.motiveschina.erp.domain.sys.collaborator.CollaboratorAccount;
import com.motiveschina.erp.domain.sys.collaborator.CollaboratorAccountRepository;
import com.motiveschina.erp.domain.sys.collaborator.CollaboratorAccountStatus;
import com.motiveschina.erp.domain.sys.collaborator.PartnerRole;
import com.motiveschina.erp.domain.sys.collaborator.PartnerRoleRepository;
import com.motiveschina.erp.domain.sys.menu.Menu;
import com.motiveschina.erp.domain.sys.menu.MenuRepository;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.domain.sys.user.*;
import com.motiveschina.erp.framework.core.Permission;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthService {

    private final DingClient dingClient;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final RoleMenuRepository roleMenuRepository;
    private final MenuRepository menuRepository;
    private final PurchasePositionRepository purchasePositionRepository;
    private final PurchaseResponsibilityRepository purchaseResponsibilityRepository;
    private final AppProperties appProperties;
    private final UserSyncer userSyncer;
    private final UserDeptRepository userDeptRepository;
    private final DeptRepository deptRepository;
    private final DeptConverter deptConverter;

    private final CollaboratorAccountRepository collaboratorAccountRepository;
    private final PartnerRoleRepository partnerRoleRepository;
    private final FactoryRepository factoryRepository;
    private final SupplierRepository supplierRepository;
    private final PasswordEncoder passwordEncoder;

    private final HttpSessionSecurityContextRepository securityContextRepository;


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
    public void login(String authCode, HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 1. 钉钉认证获取用户信息
        var token = dingClient.getUserTokenForSso(authCode);
        var ssoUserInfo = dingClient.getUserForSso(token.getAccessToken());
        var unionIdResponse = dingClient.getUserByUnionId(ssoUserInfo.getUnionId());
        var getUserResponse = dingClient.getUserByUserId(unionIdResponse.getUserid());

        // 2. 同步用户数据
        var dingUser = userSyncer.syncUser(getUserResponse);
        dingUser.setLastLoginTime(LocalDateTimeUtil.now());
        userRepository.save(dingUser);

        // 3. 建立默认身份上下文
        var defaultDept = loadDefaultDept(dingUser.getId());
        establishIdentityContext(dingUser, defaultDept, request, response);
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
    public DeptDto switchDept(String deptCode, HttpServletRequest request, HttpServletResponse response) {
        // 1. 加载当前钉钉用户
        var currentUser = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
            .map(Authentication::getDetails)
            .filter(CurrentUser.class::isInstance)
            .map(CurrentUser.class::cast)
            .orElse(CurrentUser.anonymous());
        var dingUser = currentUser.getUser();

        // 2. 加载目标部门
        var targetDept = deptRepository.findByDeptCode(deptCode)
            .orElseThrow(() -> new IllegalArgumentException("部门不存在"));

        // 3. 重新定义身份上下文
        establishIdentityContext(dingUser, targetDept, request, response);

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
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        SecurityContextHolder.clearContext();
        securityContextRepository.saveContext(SecurityContextHolder.getContext(), request,response);
    }

    /**
     * 协同账号登录
     * <p>
     * 业务含义：工厂通过用户名密码登录，建立工厂身份上下文
     * <p>
     * 业务流程：
     * 1. 验证用户名密码
     * 2. 校验账号状态
     * 3. 加载合作方信息
     * 4. 建立工厂身份上下文
     */
    @Transactional(readOnly = true)
    public void loginCollaborator(String username, String password, HttpServletRequest request, HttpServletResponse response) {
        // 1. 验证用户名存在
        var account = collaboratorAccountRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("用户名不存在"));

        // 2. 校验账号状态
        AssertionUtils.must(account.getStatus() == CollaboratorAccountStatus.ENABLED, "账号已禁用，无法登录");

        // 3. 校验密码
        AssertionUtils.must(passwordEncoder.matches(password, account.getPassword()), "密码错误");

        // 4. 加载合作方信息
        var partnerName = loadPartnerName(account.getPartnerId(), account.getPartnerType());

        // 5. 建立工厂身份上下文
        establishCollaboratorIdentityContext(account, partnerName, request, response);
    }

    /**
     * 获取当前用户授权的菜单列表
     */
    public List<MenuDto> getUserMenus() {
        var currentUser = getCurrentUser();
        var menuIds = currentUser.getMenuIds();
        if (menuIds.isEmpty()) {
            return List.of();
        }
        return menuRepository.findAllById(menuIds)
            .stream()
            .map(this::toMenuDto)
            .toList();
    }

    private CurrentUser getCurrentUser() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
            .map(Authentication::getDetails)
            .filter(CurrentUser.class::isInstance)
            .map(CurrentUser.class::cast)
            .orElse(CurrentUser.anonymous());
    }

    private MenuDto toMenuDto(Menu menu) {
        var dto = new MenuDto();
        dto.setId(menu.getId());
        dto.setParentId(menu.getParentId());
        dto.setName(menu.getName());
        dto.setPath(menu.getPath());
        dto.setComponent(menu.getComponent());
        dto.setSortOrder(menu.getSortOrder());
        dto.setType(menu.getType());
        dto.setPerms(menu.getPerms());
        dto.setStatus(menu.getStatus());
        dto.setRemark(menu.getRemark());
        return dto;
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
    private void establishIdentityContext(User user, Dept dept, HttpServletRequest request, HttpServletResponse response) {
        // 1. 查询用户身份范围，验证目标部门在范围内
        var identityScope = loadIdentityScope(user.getId());
        AssertionUtils.must(identityScope.contains(dept.getDeptCode()), "用户不属于该部门");

        // 2. 校验用户状态
        AssertionUtils.must(user.getActive(), "用户已禁用，无法登录");

        // 3. 判断管理员身份
        var isAdmin = isAdmin(user);

        // 4. 加载用户权限
        var permissions = loadPermissions(user.getId(), dept.getId(), isAdmin);

        // 5. 加载用户采购岗位
        var purchasePositions = loadPurchasePositions(user.getId(), dept.getId(), isAdmin);

        // 6. 加载用户菜单
        var menuIds = loadUserMenuIds(user.getId(), dept.getId(), isAdmin);

        // 7. 计算数据权限范围
        var dataScope = loadDataScope(dept);

        // 8. 构建身份上下文
        var currentUser = CurrentUser.builder()
            .user(user)
            .isBizer(false)
            .deptCode(dept.getDeptCode())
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

        for (Long menuId : menuIds) {
            currentUser.addMenuId(menuId);
        }

        // 9. 设置安全上下文

        var authentication = new ErpAuthentication(currentUser);
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }

    /**
     * 加载用户权限
     * <p>
     * 规则：管理员获得所有权限，普通用户按角色分配权限
     */
    private Set<String> loadPermissions(Long userId, Long deptId, boolean isAdmin) {
        if (isAdmin) {
            var allPrivileges = loadAllPrivileges();
            allPrivileges.add("ROLE_admin");
            log.info("Admin role and all privileges granted to user: {}", userId);
            return allPrivileges;
        }
        var userRoles = userRoleRepository.findByUserIdAndDeptId(userId, deptId);
        if (userRoles.isEmpty()) {
            return new HashSet<>();
        }

        var roleIds = userRoles.stream().map(UserRole::getRoleId).toList();
        return roleRepository.findAllById(roleIds).stream()
            .flatMap(r -> (r.getPermissions() != null ? r.getPermissions() : java.util.List.<String>of()).stream())
            .collect(Collectors.toCollection(HashSet::new));
    }

    /**
     * 判断管理员身份
     * <p>
     * 规则：配置文件指定或任意用户
     */
    private boolean isAdmin(User user) {
        return appProperties.getAdmin().containsUserId(user.getDingUserId())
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
    private Set<Long> loadPurchasePositions(Long userId, Long deptId, boolean isAdmin) {
        if (isAdmin) {
            return purchasePositionRepository.findAll().stream()
                .map(PurchasePosition::getId)
                .collect(Collectors.toSet());
        }
        return purchaseResponsibilityRepository.findByUserIdAndDeptId(userId, deptId).stream()
            .map(PurchaseResponsibility::getPositionId)
            .collect(Collectors.toSet());
    }

    /**
     * 加载用户菜单
     * <p>
     * 规则：管理员获得所有菜单，普通用户按角色分配获得菜单
     */
    private Set<Long> loadUserMenuIds(Long userId, Long deptId, boolean isAdmin) {
        if (isAdmin) {
            return menuRepository.findAll().stream()
                .map(Menu::getId)
                .collect(Collectors.toSet());
        }
        var roleIds = userRoleRepository.findByUserIdAndDeptId(userId, deptId)
            .stream().map(UserRole::getRoleId).toList();
        if (roleIds.isEmpty()) {
            return new HashSet<>();
        }
        return roleMenuRepository.findByRoleIdIn(roleIds)
            .stream().map(RoleMenu::getMenuId)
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
            .map(Dept::getDeptCode)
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
                .map(Dept::getDeptCode)
                .collect(Collectors.toSet());
        }

        // 规则：业务部门只能看自己部门数据
        return Collections.singleton(dept.getDeptCode());
    }

    /**
     * 建立协同账号身份上下文
     * <p>
     * 业务含义：针对协同账号，在 ERP 系统中进行认证授权
     * <p>
     * 业务流程：
     * 1. 构建 CurrentUser（工厂身份）
     * 2. 加载合作方角色
     * 3. 通过角色获得权限和菜单
     * 4. 设置安全上下文
     */
    private void establishCollaboratorIdentityContext(CollaboratorAccount account, String partnerName, HttpServletRequest request, HttpServletResponse response) {
        // 1. 构建 CurrentUser（工厂身份）
        var currentUser = CurrentUser.builder()
            .user(null)
            .isCollaborator(true)
            .collaboratorId(account.getId())
            .partnerId(account.getPartnerId())
            .partnerType(account.getPartnerType())
            .partnerName(partnerName)
            .isAnonymous(false)
            .isAdmin(false)
            .deptScope(new HashSet<>())
            .deptCode("")
            .build();

        // 2. 加载合作方角色
        var partnerRoles = partnerRoleRepository.findByPartnerIdAndPartnerType(account.getPartnerId(), account.getPartnerType());
        if (!partnerRoles.isEmpty()) {
            var roleIds = partnerRoles.stream().map(PartnerRole::getRoleId).toList();

            // 3. 通过角色获得权限
            roleRepository.findAllById(roleIds).stream()
                .flatMap(r -> (r.getPermissions() != null ? r.getPermissions() : java.util.List.<String>of()).stream())
                .forEach(currentUser::addPermission);

            // 4. 通过角色获得菜单
            roleMenuRepository.findByRoleIdIn(roleIds).stream()
                .map(RoleMenu::getMenuId)
                .forEach(currentUser::addMenuId);
        }

        // 5. 设置安全上下文（共用 ErpAuthentication）
        var authentication = new ErpAuthentication(currentUser);
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }

    /**
     * 加载合作方名称
     */
    private String loadPartnerName(Long partnerId, PartnerType partnerType) {
        if (partnerId == null || partnerType == null) {
            return "未知合作方";
        }
        if (partnerType == PartnerType.FACTORY) {
            return factoryRepository.findById(partnerId)
                .map(f -> f.getName())
                .orElse("未知工厂");
        } else if (partnerType == PartnerType.SUPPLIER) {
            return supplierRepository.findById(partnerId)
                .map(s -> s.getName())
                .orElse("未知供应商");
        }
        return "未知合作方";
    }

}
