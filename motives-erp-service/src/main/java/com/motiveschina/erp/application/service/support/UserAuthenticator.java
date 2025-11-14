package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.application.config.SystemConstants;
import com.motiveschina.erp.domain.common.user.User;
import com.motiveschina.erp.domain.common.user.UserRepository;
import com.motiveschina.erp.framework.security.Authenticator;
import com.motiveschina.erp.framework.security.Principal;
import com.motiveschina.erp.framework.security.Subject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserAuthenticator implements Authenticator {

    private final UserRepository userRepository;

    @Override
    public boolean support(Principal principal) {
        return StringUtils.equals(principal.getType(), User.PRINCIPAL_TYPE);
    }

    @Override
    public Subject authenticate(Principal principal) throws AccessDeniedException {
        var username = principal.getName();
        var user = userRepository.findByUsername(username).orElseThrow(SystemConstants.ERROR_USER_NOT_EXIST::toException);
        return new Subject(user.getId(), username, null, principal, new HashSet<>(user.getRoles()));
    }

}
