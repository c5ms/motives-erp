package com.motiveschina.erp.framework.security;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 当前安全上下文
 * 
 * 认证后的用户身份与权限信息，包含：
 * - 身份标识：principal（认证来源）、userId
 * - 用户信息：nick（显示名称）、avatar
 * - 权限信息：permissions（功能权限列表）
 * - 匿名标识：anonymous
 * 
 * 与 Principal 的关系：
 * - Principal 是 Subject 的组成部分
 * - Principal 表示"认证来源"（从哪里认证的）
 * - Subject 表示"认证结果"（认证后是谁、有什么权限）
 * 
 * 示例：
 * Principal(type="DING_USER", identifier="user001") → 钉钉用户 user001
 * Subject(userId=123, nick="张三", permissions=["ROLE_admin"])
 */
@Data
public class Subject implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final String ROLE_PREFIX = "ROLE_";

    private static final String ANONYMOUS_SUBJECT_NICK_NAME = "anonymous";
    private static final Long ANONYMOUS_SUBJECT_USER_ID = -1L;
    private static final Set<String> ANONYMOUS_AUTHORITIES = new HashSet<>(List.of(ROLE_PREFIX + "anonymous"));

    public static final Subject ANONYMOUS_INSTANCE = new Subject(
        ANONYMOUS_SUBJECT_USER_ID,
        ANONYMOUS_SUBJECT_NICK_NAME,
        "",
        null,
        ANONYMOUS_AUTHORITIES,
        true
    );

    /**
     * 认证主体标识（认证来源）
     */
    private Principal principal;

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


    public Subject() {
    }

    public Subject(Long userId, String nick, String avatar, Principal principal, Set<String> permissions) {
        this.userId = userId;
        this.nick = nick;
        this.avatar = avatar;
        this.principal = principal;
        this.permissions = permissions;
        this.anonymous = ANONYMOUS_SUBJECT_NICK_NAME.equals(nick);
    }

    public Subject(Long userId, String nick, String avatar, Principal principal, Set<String> permissions, boolean anonymous) {
        this.userId = userId;
        this.nick = nick;
        this.avatar = avatar;
        this.principal = principal;
        this.permissions = permissions;
        this.anonymous = anonymous;
    }

    public void setNick(String nick) {
        this.nick = nick;
        this.anonymous = ANONYMOUS_SUBJECT_NICK_NAME.equals(nick);
    }

    public void grant(String authority) {
        permissions.add(authority);
    }

}