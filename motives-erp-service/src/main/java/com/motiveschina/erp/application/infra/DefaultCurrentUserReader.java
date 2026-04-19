package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import com.motiveschina.erp.domain.sys.user.context.CurrentUser;
import com.motiveschina.erp.domain.sys.user.context.CurrentUserReader;
import com.motiveschina.erp.framework.security.UserDetailsReader;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * 当前用户读取器实现。
 * 从请求上下文中获取当前登录用户信息，包括用户基本信息、权限、采购岗位等。
 * 
 * 岗位数据来源：
 * - 管理员：DingUserAuthProvider 在认证时预加载所有岗位
 * - 非管理员：DingUserAuthProvider 在认证时从 UserPurchaseResponsibility 加载
 * - 本类直接从 UserDetails 获取已预加载的岗位，不再查询数据库
 */
@Slf4j
@Component
@Scope("request")
@RequiredArgsConstructor
public class DefaultCurrentUserReader implements CurrentUserReader {

    public static final String REQUEST_ATTR_CURRENT_USER = "currentUser";

    private final HttpServletRequest request;
    private final DingUserRepository dingUserRepository;

    /**
     * 创建系统默认用户实例（用于匿名用户）
     */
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
        var userDetails = UserDetailsReader.current();
        var isAnonymous = userDetails.isAnonymous();

        if (isAnonymous) {
            var systemU = system();
            return new DefaultCurrentUser(systemU, false, true);
        }

        var userId = userDetails.getUserId();
        var user = dingUserRepository.require(userId);

        var currentUser = new DefaultCurrentUser(user, userDetails.isAdmin(), false);

        for (Long positionId : userDetails.getPurchasePositionIds() != null ? userDetails.getPurchasePositionIds() : java.util.Set.<Long>of()) {
            currentUser.addPurchasePosition(positionId);
        }

        for (String permission : userDetails.getPermissions() != null ? userDetails.getPermissions() : java.util.Set.<String>of()) {
            currentUser.addPermission(permission);
        }

        return currentUser;
    }
}