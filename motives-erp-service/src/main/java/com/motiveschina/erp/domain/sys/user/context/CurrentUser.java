package com.motiveschina.erp.domain.sys.user.context;

import com.motiveschina.erp.domain.sys.user.identity.DingDept;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import org.springframework.lang.NonNull;

import java.util.Set;

/**
 * 当前登录用户的身份与权限上下文。
 * 统一接口，包含用户基本信息、角色状态、采购岗位等。
 */
public interface CurrentUser {

    /**
     * 系统用户ID, 常见使用场景：数据创建人，修改人，删除人
     */
    long getId();

    /**
     * 钉钉用户ID，用于审批流程发起等场景
     * @deprecated 钉钉用户ID已弃用，请使用getDingUser
     */
    String getUserId();

    /**
     * 用户名称
     */
    String getName();

    /**
     * 主部门ID
     * @deprecated 钉钉用户ID已弃用，请使用 getDingDept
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
     * 该用户是否是一名业务部门人员
     */
    Boolean isBizer();

    /**
     * 获取部门数据权限范围，如果返回为空，表示可查看所有部门，非空表示限定部门
     */
    Set<String> getDeptScope();

    /**
     * 获取所在部门编码，常见使用场景：创建的数据部门归属
     */
    String getDeptCode();

    /**
     * 获取关联的钉钉用户实体
     * 用于需要完整用户信息的场景
     */
    @NonNull
    DingUser getDingUser();

}
