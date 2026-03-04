package com.motiveschina.erp.application.service.support;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.service.infrastructure.SerialGenerator;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.sys.security.CurrentUser;
import com.motiveschina.erp.domain.sys.security.CurrentUserReader;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UtilityClass
public class ServiceUtils {

    public static CurrentUser getCurrentUser() {
        return getCurrentUserReader().getCurrentUser();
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
