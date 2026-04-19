package com.motiveschina.erp.framework.security;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 用户详情
 * 
 * 认证后的用户身份与权限信息，包含：
 * - 身份标识：identification（认证来源）、userId
 * - 用户信息：nick（显示名称）、avatar
 * - 权限信息：permissions（功能权限列表）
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

    public static final UserDetails ANONYMOUS_USER = new UserDetails(
        ANONYMOUS_USER_ID,
        ANONYMOUS_NICK,
        "",
        null,
        ANONYMOUS_PERMISSIONS,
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
    private Set<String> permissions;

    /**
     * 是否匿名用户
     */
    private boolean anonymous = false;


    public UserDetails() {
    }

    public UserDetails(Long userId, String nick, String avatar, Identification identification, Set<String> permissions) {
        this.userId = userId;
        this.nick = nick;
        this.avatar = avatar;
        this.identification = identification;
        this.permissions = permissions;
        this.anonymous = ANONYMOUS_NICK.equals(nick);
    }

    public UserDetails(Long userId, String nick, String avatar, Identification identification, Set<String> permissions, boolean anonymous) {
        this.userId = userId;
        this.nick = nick;
        this.avatar = avatar;
        this.identification = identification;
        this.permissions = permissions;
        this.anonymous = anonymous;
    }

    public void setNick(String nick) {
        this.nick = nick;
        this.anonymous = ANONYMOUS_NICK.equals(nick);
    }

    public void grant(String authority) {
        permissions.add(authority);
    }

}