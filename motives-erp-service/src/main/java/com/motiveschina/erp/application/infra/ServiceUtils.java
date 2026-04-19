package com.motiveschina.erp.application.infra;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.sys.user.context.CurrentUser;
import com.motiveschina.erp.domain.sys.user.context.CurrentUserReader;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UtilityClass
public class ServiceUtils {

    public static CurrentUser getCurrentUser() {
        return getCurrentUserReader().getCurrentUser();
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

    private CurrentUserReader getCurrentUserReader() {
        return SpringUtil.getBean(CurrentUserReader.class);
    }

}
