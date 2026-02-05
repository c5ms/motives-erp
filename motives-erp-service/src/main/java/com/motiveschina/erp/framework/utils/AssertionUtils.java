package com.motiveschina.erp.framework.utils;

import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.ErrorCode;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.BooleanUtils;

import java.util.function.Supplier;

@UtilityClass
public class AssertionUtils {
    /**
     * 断言失败时抛出业务异常
     *
     * @deprecated use  {@link AssertionUtils#mustNot(boolean, String)}
     */
    @Deprecated
    public static void must(boolean check, Supplier<RuntimeException> e) {
        if (BooleanUtils.isFalse(check)) {
            throw e.get();
        }
    }

    /**
     * 断言失败时抛出业务异常
     *
     * @deprecated use {@link AssertionUtils#mustNot(boolean, String)}
     */
    @Deprecated
    public static void must(boolean check, ErrorCode error) throws BusinessException {
        must(check, error::toException);
    }

    /**
     * 断言失败时抛出业务异常
     *
     * @deprecated use {@link AssertionUtils#mustNot(boolean, String)}
     */
    @Deprecated
    public static void mustNot(boolean check, Supplier<RuntimeException> e) {
        if (BooleanUtils.isTrue(check)) {
            throw e.get();
        }
    }

    /**
     * 断言失败时抛出业务异常
     *
     * @deprecated use  {@link AssertionUtils#mustNot(boolean, String)}
     */
    @Deprecated
    public static void mustNot(boolean check, ErrorCode error) throws BusinessException {
        mustNot(check, error::toException);
    }

    public static void must(boolean check, String message) throws BusinessException {
        must(check, () -> BusinessException.of(message));
    }

    public static void mustNot(boolean check, String message) throws BusinessException {
        mustNot(check, () -> BusinessException.of(message));
    }

}
