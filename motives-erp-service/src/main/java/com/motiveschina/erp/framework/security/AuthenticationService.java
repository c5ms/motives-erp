package com.motiveschina.erp.framework.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

/**
 * 认证服务（framework 层）
 * 
 * 提供登录/登出功能，封装 Spring Security 的 SecurityContext 操作：
 * - login: 认证信息存储到 SecurityContext + 持久化到 Session
 * - logout: 清除 SecurityContext + 持久化空上下文
 * 
 * 与 SubjectReader 的关系：
 * - AuthenticationService: 写入安全上下文（登录/登出）
 * - SubjectReader: 读取安全上下文（获取当前用户）
 * 
 * 调用方式：注入 Bean
 */
@Component
@RequiredArgsConstructor
public class AuthenticationService {

    private final SecurityContextRepository securityContextRepository;

    /**
     * 登录：设置认证信息并持久化
     *
     * @param authentication 认证对象
     * @param request HTTP 请求
     * @param response HTTP 响应
     */
    public void login(Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }

    /**
     * 登出：清除认证信息并持久化
     *
     * @param request HTTP 请求
     * @param response HTTP 响应
     */
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        SecurityContextHolder.clearContext();
        securityContextRepository.saveContext(SecurityContextHolder.createEmptyContext(), request, response);
    }

}