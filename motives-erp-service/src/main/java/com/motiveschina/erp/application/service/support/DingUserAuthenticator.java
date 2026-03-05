package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.application.config.SystemConstants;
import com.motiveschina.erp.domain.sys.role.RoleRepository;
import com.motiveschina.erp.domain.sys.user.DingUserRepository;
import com.motiveschina.erp.domain.sys.user.DingUserRoleRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.security.Authenticator;
import com.motiveschina.erp.framework.security.Principal;
import com.motiveschina.erp.framework.security.Subject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.StringUtils;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class DingUserAuthenticator implements Authenticator {

    private static final String ROLE_PREFIX = "ROLE_";

    private final DingUserRepository dingUserRepository;
    private final DingUserRoleRepository dingUserRoleRepository;
    private final RoleRepository roleRepository;

    @Override
    public boolean support(Principal principal) {
        return StringUtils.equals(principal.getType(), SystemConstants.PRINCIPAL_DING_USER);
    }

    @Override
    public Subject authenticate(Principal principal) {
        var dingUserId = principal.getName();
        var user = dingUserRepository.findByUserId(dingUserId).orElseThrow(() -> BusinessException.of("用户不存在"));
        var authorities = dingUserRoleRepository.findByDingUserId(user.getId()).stream()
            .flatMap(ur -> roleRepository.findById(ur.getRoleId()).stream())
            .flatMap(r -> (r.getPermissions() != null ? r.getPermissions() : java.util.List.<String>of()).stream())
            .map(p -> ROLE_PREFIX + p)
            .collect(Collectors.toCollection(HashSet::new));
        return new Subject(user.getId(), user.getName(), user.getAvatar(), principal, authorities);
    }

}
