package com.motiveschina.erp.application.controller;

import cn.hutool.core.util.IdUtil;
import com.aliyun.tea.TeaException;
import com.motiveschina.erp.application.model.dto.AuthenticationDto;
import com.motiveschina.erp.application.model.dto.DIngLoginSettingDto;
import com.motiveschina.erp.application.model.dto.LoginResult;
import com.motiveschina.erp.application.service.DingUserService;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.security.AuthenticationService;
import com.motiveschina.erp.framework.security.UserDetailsReader;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final DingClient dingClient;
    private final DingUserService dingUserService;
    private final AuthenticationService authenticationService;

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
            authenticationService.login(authentication, request, response);
            return LoginResult.ok();
        } catch (TeaException e) {
            throw BusinessException.of(e.getMessage());
        }
    }


    @Operation(summary = "登出")
    @PostMapping("auth.logout")
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        authenticationService.logout(request, response);
    }


    @Operation(summary = "获取当前用户")
    @GetMapping("auth.current")
    public AuthenticationDto current() {
        var userDetails = UserDetailsReader.current();
        var userDto = dingUserService.findById(userDetails.getUserId()).orElse(null);
        return new AuthenticationDto()
            .setUserDetails(userDetails)
            .setUser(userDto);
    }

}