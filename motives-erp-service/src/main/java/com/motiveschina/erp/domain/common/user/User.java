package com.motiveschina.erp.domain.common.user;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "sys_user")
@Getter
@Setter
@FieldNameConstants
public class User extends AbstractDomainRoot {
    public static final String PRINCIPAL_TYPE = "sys_user";

    public static final Long SYSTEM_USER_ID = -1L;
    public static final Long SYSTEM_UDEPT_ID = -1L;
    /**
     * 用户名
     */
    @Column(name = "username", nullable = false, length = 50, unique = true)
    private String username;
    /**
     * 密码
     */
    @Column(name = "password", nullable = false, length = 100)
    private String password;
    /**
     * 姓名
     */
    @Column(name = "real_name", nullable = false, length = 100)
    private String realName;
    /**
     * 邮箱
     */
    @Column(name = "email", length = 100)
    private String email;
    /**
     * 手机号
     */
    @Column(name = "mobile", length = 20)
    private String mobile;
    /**
     * 所属部门ID
     */
    @Column(name = "department_id", nullable = false)
    private Long departmentId;
    /**
     * 是否启用
     */
    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;
    /**
     * 最后登录时间
     */
    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;
    /**
     * 用户角色列表（JSON格式存储）
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "roles", columnDefinition = "TEXT")
    private List<String> roles;

    public static User system() {
        User system = new User();
        system.setDepartmentId(SYSTEM_UDEPT_ID);
        system.setEnabled(true);
        system.setRoles(List.of("ROLE_ADMIN"));
        system.setUsername("system");
        system.setId(SYSTEM_USER_ID);
        return system;
    }

    public boolean isSystem() {
        return Objects.equals(SYSTEM_USER_ID, this.getId());
    }

    /**
     * 添加角色
     */
    public void addRole(String role) {
        this.roles.add(role);
    }

    /**
     * 移除角色
     */
    public void removeRole(String role) {
        this.roles.remove(role);
    }

    /**
     * 检查是否有指定角色
     */
    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    /**
     * 更新最后登录时间
     */
    public void updateLastLoginTime() {
        this.lastLoginTime = LocalDateTime.now();
    }

    /**
     * 修改密码
     */
    public void changePassword(String newPassword) {
        this.password = newPassword;
    }


}
