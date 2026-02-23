package com.motiveschina.erp.application.controller;

import cn.hutool.core.util.IdUtil;
import com.aliyun.tea.TeaException;
import com.motiveschina.erp.application.model.dto.AuthenticationDto;
import com.motiveschina.erp.application.model.dto.DIngLoginSettingDto;
import com.motiveschina.erp.application.model.dto.LoginResult;
import com.motiveschina.erp.application.service.DingUserService;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final DingClient dingClient;
    private final DingUserService dingUserService;
    private final SecurityContextRepository securityContextRepository;

    @GetMapping("auth.getDingLoginSetting")
    public DIngLoginSettingDto getDingLoginSetting(@RequestParam("redirect") String redirect) {
        var dto = new DIngLoginSettingDto();
        var id = IdUtil.fastUUID();
        dto.setId(id);
        dto.setUrl(dingClient.getDingSsoLoginUrl(redirect));
        return dto;
    }

    @GetMapping("auth.loginByDingDing")
    public LoginResult loginByDingDing(@RequestParam String authCode, HttpServletRequest request, HttpServletResponse response) throws Exception {
        try {
            var authentication = dingUserService.authorize(authCode);

            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, request, response);

            return LoginResult.ok();
        } catch (TeaException e) {
            throw BusinessException.of(e.getMessage());
        }
    }


    @Operation(summary = "登出")
    @PostMapping("auth.logout")
    public void logout(HttpSession session) {
        session.invalidate();
    }


    @Operation(summary = "获取当前用户")
    @GetMapping("auth.current")
    public AuthenticationDto current() {
        var subject = SecurityUtils.getCurrentSubject();
        var userDto = dingUserService.findById(subject.getUserId()).orElse(null);
        return new AuthenticationDto()
            .setSubject(subject)
            .setUser(userDto);
    }

}
