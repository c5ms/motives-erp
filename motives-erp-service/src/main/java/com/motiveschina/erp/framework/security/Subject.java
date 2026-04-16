package com.motiveschina.erp.framework.security;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 当前系统访问授权概要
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
     * 用户主体身份
     */
    private Principal principal;

    /**
     * 系统用户 ID
     */
    private Long userId;

    /**
     * 授权名称，通常是可以给用户看的名称，比如昵称
     */
    private String nick;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 可用权限,构造后不要写入任何数据
     */
    private Set<String> permissions;

    /**
     * 创建时间
     */
    private LocalDateTime createAt = LocalDateTime.now();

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
