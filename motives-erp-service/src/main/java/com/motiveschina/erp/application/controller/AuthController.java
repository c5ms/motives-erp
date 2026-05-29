package com.motiveschina.erp.application.controller;

import cn.hutool.core.util.IdUtil;
import com.aliyun.tea.TeaException;
import com.motiveschina.erp.application.converter.AuthConverter;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.AuthedUserDto;
import com.motiveschina.erp.application.model.dto.DIngLoginSettingDto;
import com.motiveschina.erp.application.model.dto.LoginResult;
import com.motiveschina.erp.application.model.vo.SystemGroupInfoVo;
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
    public LoginResult loginByDingDing(@RequestParam String authCode, HttpServletRequest request, HttpServletResponse response) throws Exception {
        try {
            authService.login(authCode, request, response);
            return LoginResult.ok();
        } catch (TeaException e) {
            throw BusinessException.of(e.getMessage());
        }
    }


    @Operation(summary = "登出")
    @PostMapping("auth.logout")
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        authService.logout(request, response);
    }


    @Operation(summary = "获取当前用户")
    @GetMapping("auth.current")
    public AuthedUserDto current() {
        var userDetails = ServiceUtils.getCurrentUser();
        return authConverter.toAuthedUserDto(userDetails);
    }

    @Operation(summary = "获取可选择的系统组织架构列表")
    @GetMapping("auth.getAccessibleSystemGroupList")
    public List<SystemGroupInfoVo> getAccessibleSystemGroupList() {
        var currentUser = ServiceUtils.getCurrentUser();
        return authService.getAccessibleSystemGroupList(currentUser.getId());
    }

    @Operation(summary = "切换用户当前身份")
    @PostMapping("auth.switchIdentity")
    public SystemGroupInfoVo switchIdentity(@Parameter(description = "系统组织架构编号") @RequestParam String deptCode,
                                            HttpServletRequest request, HttpServletResponse response) {
        authService.switchDept(deptCode, request, response);
        return authService.getCurrentSystemGroup(ServiceUtils.getCurrentUser().getId(), deptCode);
    }

    @Operation(summary = "获取用户当前身份")
    @GetMapping("auth.getCurrentSystemGroup")
    public SystemGroupInfoVo getCurrentSystemGroup(@Parameter(description = "当前系统组织架构编号（可选）") @RequestParam(required = false) String deptCode) {
        var currentUser = ServiceUtils.getCurrentUser();
        var effectiveDeptCode = deptCode != null ? deptCode : currentUser.getDeptCode();
        return authService.getCurrentSystemGroup(currentUser.getId(), effectiveDeptCode);
    }

}
