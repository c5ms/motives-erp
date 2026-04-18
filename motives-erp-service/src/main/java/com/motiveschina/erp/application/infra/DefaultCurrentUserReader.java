package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.domain.sys.user.*;
import com.motiveschina.erp.domain.sys.user.context.CurrentUser;
import com.motiveschina.erp.domain.sys.user.context.CurrentUserReader;
import com.motiveschina.erp.framework.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Scope("request")
@RequiredArgsConstructor
public class DefaultCurrentUserReader implements CurrentUserReader {

    public static final String REQUEST_ATTR_CURRENT_USER = "currentUser";

    private final HttpServletRequest request;
    private final DingUserRepository dingUserRepository;
    private final DingUserPurchaseRoleRepository dingUserPurchaseRoleRepository;

    public static DingUser system() {
        DingUser system = new DingUser();
        system.setActive(true);
        system.setName("系统");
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
        boolean isAdmin = SecurityUtils.isAdmin();
        boolean isAnonymous = SecurityUtils.isAnonymous();

        if (isAnonymous) {
            var systemU = system();
            return new DefaultCurrentUser(systemU, isAdmin, isAnonymous);
        }

        var userId = SecurityUtils.getCurrentSubject().getUserId();
        var user = dingUserRepository.require(userId);

        var currentUser = new DefaultCurrentUser(user, isAdmin, isAnonymous);
        
        if (!isAdmin && !isAnonymous) {
            var userPurchaseRoles = dingUserPurchaseRoleRepository.findByDingUserId(user.getId());
            for (DingUserPurchaseRole upr : userPurchaseRoles) {
                currentUser.addPurchaseRoleId(upr.getPurchaseRoleId());
            }
        }
        return currentUser;
    }
}
