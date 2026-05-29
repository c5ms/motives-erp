package com.motiveschina.erp.application.infra;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@Slf4j
@UtilityClass
public class ServiceUtils {

    public static CurrentUser getCurrentUser() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
            .map(Authentication::getDetails)
            .filter(CurrentUser.class::isInstance)
            .map(CurrentUser.class::cast)
            .orElse(CurrentUser.anonymous());
    }

    public static DingUser getDingUser() {
        return getCurrentUser().getDingUser();
    }

    public static OrderNo nextNo(String typeCode) {
        return getSerialManager().nextNo(typeCode);
    }

    private SerialGenerator getSerialManager() {
        return SpringUtil.getBean(SerialGenerator.class);
    }

}
