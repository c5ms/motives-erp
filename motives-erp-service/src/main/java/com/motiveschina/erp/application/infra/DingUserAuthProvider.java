package com.motiveschina.erp.application.infra;

import cn.hutool.core.util.ClassUtil;
import com.motiveschina.erp.application.common.AppProperties;
import com.motiveschina.erp.application.common.Permissions;
import com.motiveschina.erp.domain.sys.user.DingUserRepository;
import com.motiveschina.erp.domain.sys.user.DingUserRoleRepository;
import com.motiveschina.erp.domain.sys.user.RoleRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.security.ErpAuthentication;
import com.motiveschina.erp.framework.security.Identification;
import com.motiveschina.erp.framework.security.IdentificationToken;
import com.motiveschina.erp.framework.security.UserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.stream.Collectors;

import static com.motiveschina.erp.framework.security.UserDetails.ROLE_ADMIN;

/**
 * 钉钉用户认证提供者
 * <p>
 * 实现 Spring Security AuthenticationProvider，负责钉钉用户认证。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DingUserAuthProvider implements AuthenticationProvider {

    private final DingUserRepository dingUserRepository;
    private final DingUserRoleRepository dingUserRoleRepository;
    private final RoleRepository roleRepository;
    private final AppProperties appProperties;

    @Override
    public boolean supports(Class<?> authentication) {
        return IdentificationToken.class.isAssignableFrom(authentication);
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        IdentificationToken token = (IdentificationToken) authentication;
        Identification identification = (Identification) token.getPrincipal();
        String credential = (String) token.getCredentials();

        var dingUserId = identification.getIdentifier();
        var dingUser = dingUserRepository.findByUserId(dingUserId).orElseThrow(() -> BusinessException.of("用户不存在"));

        var permissions = dingUserRoleRepository.findByDingUserId(dingUser.getId()).stream()
            .flatMap(ur -> roleRepository.findById(ur.getRoleId()).stream())
            .flatMap(r -> (r.getPermissions() != null ? r.getPermissions() : java.util.List.<String>of()).stream())
            .collect(Collectors.toCollection(HashSet::new));

        if (appProperties.getAdmin().containsUserId(dingUser.getUserId()) || appProperties.getAdmin().containsUserId("any")) {
            permissions.add(ROLE_ADMIN);
            log.info("Admin role granted to user: {}", dingUser.getUserId());
        }

        var userDetails = new UserDetails(dingUser.getId(), dingUser.getName(), dingUser.getAvatar(), identification, permissions);

        return new ErpAuthentication(identification, userDetails, credential);
    }

}
