package com.motiveschina.erp.framework.utils;

import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.permission.Permit;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.BooleanUtils;

@UtilityClass
public class AssertionUtils {
    public static void must(boolean check, String message) throws BusinessException {
        if (BooleanUtils.isFalse(check)) {
            throw BusinessException.of(message);
        }
    }

    public static void mustNot(boolean check, String message) throws BusinessException {
        if (BooleanUtils.isTrue(check)) {
            throw BusinessException.of(message);
        }
    }

    public static void must(Permit permit) throws BusinessException {
        must(permit.isAllow(), permit.getDenyReason());
    }
}
