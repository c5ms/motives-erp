package com.motiveschina.erp.domain.sys.user.permission;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 用户-角色授权实体。
 * 表示用户被授予的功能角色，用于RBAC权限控制。
 * <p>
 * 核心概念：
 * - 用户通过此关联获得Role定义的所有功能权限
 * - 一个用户可以关联多个角色
 */
@Entity
@Table(name = "sys_user_role")
@Getter
@Setter
@FieldNameConstants
public class UserRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 用户ID，关联DingUser.id
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 角色ID，关联Role.id
     */
    @Column(name = "role_id", nullable = false)
    private Long roleId;
}
