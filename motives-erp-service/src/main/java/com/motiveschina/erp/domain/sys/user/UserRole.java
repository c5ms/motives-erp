package com.motiveschina.erp.domain.sys.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 用户-角色授权实体。
 * 表示用户在某个部门被授予的功能角色，用于RBAC权限控制。
 * <p>
 * 核心概念：
 * - 用户在不同部门可能有不同角色
 * - 通过 user_id + dept_id + role_id 唯一确定一条授权
 */
@Entity
@Table(name = "sys_user_role", uniqueConstraints = {
    @UniqueConstraint(name = "uk_user_dept_role", columnNames = {"user_id", "dept_id", "role_id"})
})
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
     * 部门ID，关联Dept.id
     */
    @Column(name = "dept_id", nullable = false)
    private Long deptId;

    /**
     * 角色ID，关联Role.id
     */
    @Column(name = "role_id", nullable = false)
    private Long roleId;
}
