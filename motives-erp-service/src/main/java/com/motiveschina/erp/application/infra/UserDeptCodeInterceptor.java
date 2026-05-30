package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.annotation.Nonnull;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Objects;

/**
 * 用户部门代码校验拦截器。
 * 校验前端传递的 x-app-dept-code header 与当前用户的部门代码是否一致。
 */
@Slf4j
@Component
public class UserDeptCodeInterceptor implements HandlerInterceptor {

    private static final String HEADER_USER_DEPT_CODE = "x-app-dept-code";

    @Override
    public boolean preHandle(@Nonnull HttpServletRequest request, @Nonnull HttpServletResponse response, @Nonnull Object handler) {
        // 规则：校验前端传递的部门代码与当前用户的部门代码是否一致
        String headerDeptCode = request.getHeader(HEADER_USER_DEPT_CODE);

        if (StringUtils.isNotBlank(headerDeptCode)) {
            CurrentUser currentUser = ServiceUtils.getCurrentUser();

            if (!currentUser.isAnonymous()) {
                String userDeptCode = currentUser.getDeptCode();
                AssertionUtils.must(Objects.equals(headerDeptCode, userDeptCode), "您的身份已变更，请刷新页面后重试");
            }
        }

        return true;
    }
}
