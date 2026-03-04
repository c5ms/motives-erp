package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.sys.security.CurrentUser;
import com.motiveschina.erp.domain.sys.security.CurrentUserReader;
import com.motiveschina.erp.domain.sys.user.DingUser;
import com.motiveschina.erp.domain.sys.user.DingUserRepository;
import com.motiveschina.erp.framework.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Scope("request")
@RequiredArgsConstructor
public class DefaultCurrentUserReader implements CurrentUserReader {

    public static final String REQUEST_ATTR_CURRENT_USER = "currentUser";

    private final HttpServletRequest request;
    private final DingUserRepository dingUserRepository;

    public static DingUser system() {
        DingUser system = new DingUser();
        system.setActive(true);
        system.setName("系统");
        system.setRoles(List.of("ROLE_ADMIN"));
        system.setId(-1L);
        system.setUserId("-1");
        system.setDeptId(-1L);
        return system;
    }

    @Override
    public CurrentUser getCurrentUser() {
        var currentUser = request.getAttribute(REQUEST_ATTR_CURRENT_USER);

        if (null == currentUser) {
            synchronized (request) {
                currentUser = request.getAttribute(REQUEST_ATTR_CURRENT_USER);
                if (null == currentUser) {
                    currentUser = doGetCurrentUserInternally();
                    request.setAttribute(REQUEST_ATTR_CURRENT_USER, currentUser);
                }
            }
        }
        return (CurrentUser) currentUser;
    }

    private @NonNull DefaultCurrentUser doGetCurrentUserInternally() {
        if (SecurityUtils.isAnonymous()) {
            var systemU = system();
            return new DefaultCurrentUser(systemU);
        }

        var userId = SecurityUtils.getCurrentSubject().getUserId();
        var user = dingUserRepository.require(userId);

        var currentUser = new DefaultCurrentUser(user);
        currentUser.allowPurchase("type_test_1");
        return currentUser;
    }
}
