package com.motiveschina.erp.application.controller;

import cn.hutool.core.util.IdUtil;
import com.aliyun.tea.TeaException;
import com.motiveschina.erp.application.converter.AuthConverter;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.service.AuthService;
import com.motiveschina.erp.framework.core.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final DingClient dingClient;
    private final AuthService authService;
    private final AuthConverter authConverter;


    @GetMapping("auth.getDingLoginSetting")
    public DIngLoginSettingDto getDingLoginSetting(@RequestParam("redirect") String redirect) {
        var dto = new DIngLoginSettingDto();
        var id = IdUtil.fastUUID();
        dto.setId(id);
        dto.setUrl(dingClient.getDingSsoLoginUrl(redirect));
        return dto;
    }

    @GetMapping("auth.loginByDingDing")
    public LoginResult loginByDingDing(@RequestParam String authCode,
                                       HttpServletRequest request,
                                       HttpServletResponse response) throws Exception {
        try {
            authService.login(authCode, request, response);
            return LoginResult.ok();
        } catch (TeaException e) {
            throw BusinessException.of(e.getMessage());
        }
    }


    @Operation(summary = "登出")
    @PostMapping("auth.logout")
    public void logout(HttpServletRequest request,HttpServletResponse response) {
        authService.logout(request,response);
    }

    @Operation(summary = "协同账号登录")
    @PostMapping("auth.loginCollaborator")
    public LoginResult loginCollaborator(@Parameter(description = "用户名") @RequestParam String username,
                                         @Parameter(description = "密码") @RequestParam String password,
                                         HttpServletRequest request,
                                         HttpServletResponse response) {
        authService.loginCollaborator(username, password, request, response);
        return LoginResult.ok();
    }


    @Operation(summary = "获取当前用户")
    @GetMapping("auth.current")
    public AuthedUserDto current() {
        var userDetails = ServiceUtils.getCurrentUser();
        return authConverter.toAuthedUserDto(userDetails);
    }

    @Operation(summary = "列出用户可选择的部门")
    @GetMapping("auth.listDepts")
    public List<DeptDto> listDepts() {
        var currentUser = ServiceUtils.getCurrentUser();
        return authService.listDepts(currentUser.getId());
    }

    @Operation(summary = "切换用户部门")
    @PostMapping("auth.switchDept")
    public DeptDto switchDept(@Parameter(description = "部门编号") @RequestParam String deptCode,
                              HttpServletRequest request,
                              HttpServletResponse response) {
        return authService.switchDept(deptCode, request, response);
    }

    @Operation(summary = "获取当前用户授权的菜单列表")
    @GetMapping("auth.getMenus")
    public List<MenuDto> getMenus() {
        return authService.getUserMenus();
    }

}
