package com.motiveschina.erp.application.infra;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.sys.user.CurrentUser;
import com.motiveschina.erp.domain.sys.user.CurrentUserReader;
import com.motiveschina.erp.domain.sys.user.DingUser;
import com.motiveschina.erp.framework.core.BusinessException;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UtilityClass
public class ServiceUtils {

    public static CurrentUser getCurrentUser() {
        return getCurrentUserReader().getCurrentUser();
    }

    public static DingUser getDingUser() {
        CurrentUser currentUser = getCurrentUserReader().getCurrentUser();
        if (currentUser instanceof DefaultCurrentUser defaultCurrentUser) {
            return defaultCurrentUser.getDingUser();
        }
        throw BusinessException.of("CurrentUser 类型不正确: " + currentUser.getClass());
    }

    public static OrderNo nextNo(String typeCode) {
        return getSerialManager().nextNo(typeCode);
    }

    private SerialGenerator getSerialManager() {
        return SpringUtil.getBean(SerialGenerator.class);
    }

    private CurrentUserReader getCurrentUserReader() {
        return SpringUtil.getBean(CurrentUserReader.class);
    }

}
