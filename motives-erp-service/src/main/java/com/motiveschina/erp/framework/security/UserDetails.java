package com.motiveschina.erp.framework.security;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 用户详情。
 *
 * 认证后的用户身份与权限信息，包含：
 * - 身份标识：identification（认证来源）、userId
 * - 用户信息：nick（显示名称）、avatar
 * - 权限信息：permissions（功能权限列表）
 * - 采购岗位：purchasePositionIds（采购岗位ID列表）
 * - 匿名标识：anonymous
 *
 * 与 Identification 的关系：
 * - Identification 是 UserDetails 的组成部分
 * - Identification 表示"认证来源"（从哪里认证的）
 * - UserDetails 表示"认证结果"（认证后是谁、有什么权限）
 */
@Data
public class UserDetails implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final String ROLE_PREFIX = "ROLE_";

    private static final String ANONYMOUS_NICK = "anonymous";
    private static final Long ANONYMOUS_USER_ID = -1L;
    private static final Set<String> ANONYMOUS_PERMISSIONS = new HashSet<>(List.of(ROLE_PREFIX + "anonymous"));
    private static final Set<Long> ANONYMOUS_POSITIONS = new HashSet<>();

    public static final String ROLE_ADMIN = ROLE_PREFIX+"admin";
    public static final UserDetails ANONYMOUS_USER = new UserDetails(
        ANONYMOUS_USER_ID,
        ANONYMOUS_NICK,
        "",
        null,
        ANONYMOUS_PERMISSIONS,
        ANONYMOUS_POSITIONS,
        true
    );

    /**
     * 身份标识（认证来源）
     */
    private Identification identification;

    /**
     * 系统用户 ID
     */
    private Long userId;

    /**
     * 用户显示名称
     */
    @JsonProperty("nickName")
    private String nick;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 功能权限列表
     */
    private Set<String> permissions = new HashSet<>();

    /**
     * 采购岗位ID列表
     */
    private Set<Long> purchasePositionIds = new HashSet<>();

    /**
     * 是否匿名用户
     */
    private boolean anonymous;

    public UserDetails() {
    }

    /**
     * 创建用户详情（使用默认值初始化集合字段）
     */
    public UserDetails(Long userId, String nick, String avatar, Identification identification, 
                       Set<String> permissions, Set<Long> purchasePositionIds, boolean anonymous) {
        this.userId = userId;
        this.nick = nick;
        this.avatar = avatar;
        this.identification = identification;
        this.permissions = permissions != null ? permissions : new HashSet<>();
        this.purchasePositionIds = purchasePositionIds != null ? purchasePositionIds : new HashSet<>();
        this.anonymous = anonymous;
    }

    /**
     * 创建用户详情（不包含采购岗位，使用默认空集合）
     */
    public UserDetails(Long userId, String nick, String avatar, Identification identification, 
                       Set<String> permissions, boolean anonymous) {
        this(userId, nick, avatar, identification, permissions, new HashSet<>(), anonymous);
    }

    public boolean isAdmin() {
        return permissions.contains(ROLE_ADMIN);
    }
}
