package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.common.user.CurrentUser;
import com.motiveschina.erp.domain.common.user.CurrentUserReader;
import com.motiveschina.erp.domain.common.user.DingUser;
import com.motiveschina.erp.domain.common.user.DingUserRepository;
import com.motiveschina.erp.framework.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DingCurrentUserReader implements CurrentUserReader {
    private final DingUserRepository dingUserRepository;

    @Override
    public CurrentUser getCurrentUser() {
        if (SecurityUtils.isAnonymous()) {
            return DingUser.system();
        }
        var userId = SecurityUtils.getCurrentSubject().getUserId();
        return dingUserRepository.require(userId);
    }
}
