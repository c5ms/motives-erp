package com.motiveschina.erp.framework.security;

import jakarta.annotation.Nonnull;
import lombok.experimental.UtilityClass;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * 用户详情读取器（framework 层专用）
 * 
 * 从 Spring Security Context 读取当前 UserDetails。
 * 仅提供静态方法，适用于 Filter/Interceptor 等无法注入的场景。
 * 
 * 与 AuthenticationService 的关系：
 * - UserDetailsReader: 读取用户详情（获取当前用户）
 * - AuthenticationService: 写入用户详情（登录/登出）
 */
@UtilityClass
public class UserDetailsReader {

    /**
     * 获取当前用户详情
     *
     * @return 当前用户详情（匿名用户返回 ANONYMOUS_USER）
     */
    @Nonnull
    public static UserDetails current() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
            .map(Authentication::getDetails)
            .filter(UserDetails.class::isInstance)
            .map(UserDetails.class::cast)
            .orElse(UserDetails.ANONYMOUS_USER);
    }

}