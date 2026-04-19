package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.application.common.AppProperties;
import com.motiveschina.erp.domain.sys.user.DingUser;
import com.motiveschina.erp.domain.sys.user.DingUserPurchaseRole;
import com.motiveschina.erp.domain.sys.user.DingUserPurchaseRoleRepository;
import com.motiveschina.erp.domain.sys.user.DingUserRepository;
import com.motiveschina.erp.domain.sys.user.context.CurrentUser;
import com.motiveschina.erp.domain.sys.user.context.CurrentUserReader;
import com.motiveschina.erp.framework.security.UserDetails;
import com.motiveschina.erp.framework.security.UserDetailsReader;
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

    private static final String ROLE_ADMIN = "ROLE_admin";

    private final HttpServletRequest request;
    private final DingUserRepository dingUserRepository;
    private final DingUserPurchaseRoleRepository dingUserPurchaseRoleRepository;
    private final AppProperties appProperties;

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
        UserDetails userDetails = UserDetailsReader.current();
        boolean isAnonymous = userDetails.isAnonymous();

        if (isAnonymous) {
            var systemU = system();
            return new DefaultCurrentUser(systemU, false, isAnonymous);
        }

        var userId = userDetails.getUserId();
        var user = dingUserRepository.require(userId);

        boolean isAdmin = userDetails.getPermissions().contains(ROLE_ADMIN)
                          || appProperties.getAdmin().containsUserId(user.getUserId());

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