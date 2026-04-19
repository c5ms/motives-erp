package com.motiveschina.erp.framework.security;

import jakarta.annotation.Nonnull;
import lombok.experimental.UtilityClass;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * 安全上下文读取器（framework 层专用）
 * 
 * 从 Spring Security Context 读取当前 Subject。
 * 仅提供静态方法，适用于 Filter/Interceptor 等无法注入的场景。
 * 
 * 与 AuthenticationService 的关系：
 * - SubjectReader: 读取安全上下文（获取当前用户）
 * - AuthenticationService: 写入安全上下文（登录/登出）
 * 
 * 调用方式：静态方法
 */
@UtilityClass
public class SubjectReader {

    /**
     * 获取当前安全上下文
     *
     * @return 当前安全上下文（匿名用户返回 ANONYMOUS_INSTANCE）
     */
    @Nonnull
    public static Subject current() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
            .map(Authentication::getDetails)
            .filter(Subject.class::isInstance)
            .map(Subject.class::cast)
            .orElse(Subject.ANONYMOUS_INSTANCE);
    }

}