package com.motiveschina.erp.application.controller;

import cn.hutool.core.util.IdUtil;
import com.aliyun.tea.TeaException;
import com.motiveschina.erp.application.converter.AuthConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.AuthedUserDto;
import com.motiveschina.erp.application.model.dto.DIngLoginSettingDto;
import com.motiveschina.erp.application.model.dto.LoginResult;
import com.motiveschina.erp.application.model.vo.DeptInfoVo;
import com.motiveschina.erp.application.service.AutoCreateSystemGroupService;
import com.motiveschina.erp.application.service.DingUserService;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.application.service.AuthService;
import com.motiveschina.erp.framework.core.TraceUserReader;
import com.motiveschina.erp.framework.utils.AssertionUtils;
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
    private final DingUserService dingUserService;
    private final AutoCreateSystemGroupService autoCreateSystemGroupService;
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
            var authentication = dingUserService.authorize(authCode);
            authService.login(authentication, request, response);
            var userDetails = UserDetailsReader.current();
            autoCreateSystemGroupService.checkAndCreateSystemGroup(userDetails.getUserId());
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

    @Operation(summary = "获取可选择的部门列表")
    @GetMapping("auth.getAccessibleDeptList")
    public List<DeptInfoVo> getAccessibleDeptList() {
        var userDetails = UserDetailsReader.current();
        return autoCreateSystemGroupService.getAccessibleDeptList(userDetails.getUserId());
    }

    @Operation(summary = "切换用户当前身份")
    @PostMapping("auth.switchIdentity")
    public DeptInfoVo switchIdentity(@Parameter(description = "部门ID") @RequestParam Long deptId) {
        var userDetails = UserDetailsReader.current();
        AssertionUtils.must(autoCreateSystemGroupService.isValidDept(userDetails.getUserId(), deptId), "无效的部门身份");
        return autoCreateSystemGroupService.getCurrentDept(userDetails.getUserId(), deptId);
    }

    @Operation(summary = "获取用户当前身份")
    @GetMapping("auth.getCurrentDept")
    public DeptInfoVo getCurrentDept(@Parameter(description = "当前部门ID（可选）") @RequestParam(required = false) Long currentDeptId) {
        var userDetails = UserDetailsReader.current();
        return autoCreateSystemGroupService.getCurrentDept(userDetails.getUserId(), currentDeptId);
    }

}
