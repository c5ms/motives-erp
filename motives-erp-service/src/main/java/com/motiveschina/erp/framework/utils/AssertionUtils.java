package com.motiveschina.erp.framework.utils;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.BooleanUtils;

import java.util.Objects;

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

    public static void mustNotNull(Object object, String message) throws BusinessException {
        must(Objects.nonNull(object), message);
    }
    public static void mustNull(Object object, String message) throws BusinessException {
        must(Objects.isNull(object), message);
    }


    public static void must(Allow allow) throws BusinessException {
        must(allow.isAllow(), allow.getDenyReason());
    }

    public static void mustHasTheSameId(AbstractDomainRoot entity1, AbstractDomainRoot entity2, String message) throws BusinessException {
        must(hasTheSameId(entity1, entity2), message);
    }

    public boolean hasTheSameId(AbstractDomainRoot entity1, AbstractDomainRoot entity2) {
        if (null == entity1) {
            return false;
        }
        if (null == entity2) {
            return false;
        }
        return Objects.equals(entity1.getId(), entity2.getId());
    }

    public boolean hasTheSameId(AbstractDomainRoot entity1, Long id) {
        if (null == entity1) {
            return false;
        }
        return Objects.equals(entity1.getId(), id);
    }
}
