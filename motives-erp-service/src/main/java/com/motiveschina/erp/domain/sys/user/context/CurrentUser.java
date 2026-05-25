package com.motiveschina.erp.domain.sys.user.context;

import com.motiveschina.erp.domain.sys.user.identity.DingUser;

import java.util.Set;

/**
 * 当前登录用户的身份与权限上下文。
 * 统一接口，包含用户基本信息、角色状态、采购岗位等。
 */
public interface CurrentUser {

    /**
     * 系统用户ID
     */
    long getId();

    /**
     * 钉钉用户ID，用于审批流程发起等场景
     */
    String getUserId();

    /**
     * 用户名称
     */
    String getName();

    /**
     * 主部门ID
     */
    long getDeptId();

    /**
     * 是否匿名用户
     */
    boolean isAnonymous();

    /**
     * 是否管理员
     */
    boolean isAdmin();

    /**
     * 获取采购岗位ID列表
     */
    Set<Long> getPurchasePositions();

    /**
     * 获取权限列表
     */
    Set<String> getPermissions();

    /**
     * 获取关联的钉钉用户实体
     * 用于需要完整用户信息的场景
     */
    DingUser getDingUser();
}
