package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.UserConverter;
import com.motiveschina.erp.application.model.command.LoginCommand;
import com.motiveschina.erp.application.model.dto.AuthenticationDto;
import com.motiveschina.erp.application.model.dto.LoginResult;
import com.motiveschina.erp.application.service.AuthService;
import com.motiveschina.erp.domain.common.user.UserRepository;
import com.motiveschina.erp.framework.security.Principal;
import com.motiveschina.erp.framework.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "认证管理", description = "用户认证接口")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserConverter userConverter;
    private final UserRepository userRepository;
    private final SecurityContextRepository securityContextRepository;

    @Operation(summary = "登录")
    @PostMapping("auth.login")
    public LoginResult login(@RequestBody LoginCommand command, HttpServletRequest request, HttpServletResponse response) {
        // 认证用户命名/密码
        var username = command.getUsername();
        var password = command.getPassword();
        var authentication = authService.authenticate(username, password).map(authService::authenticate);
        if (authentication.isEmpty()) {
            return LoginResult.ng();
        }

        // 存储认证信息
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication.get());
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        return LoginResult.ok();
    }

    @Operation(summary = "登出")
    @PostMapping("auth.logout")
    public void logout(HttpSession session) {
        session.invalidate();
    }

    @Operation(summary = "获取当前用户")
    @GetMapping("auth.current")
    public AuthenticationDto current() {
        var userDto = SecurityUtils.getPrincipal()
            .map(Principal::getName)
            .flatMap(userRepository::findByUsername)
            .map(userConverter::toDto)
            .orElse(null);

        var subject = SecurityUtils.getCurrentSubject();

        return AuthenticationDto.builder()
            .subject(subject)
            .user(userDto)
            .build();
    }
}
