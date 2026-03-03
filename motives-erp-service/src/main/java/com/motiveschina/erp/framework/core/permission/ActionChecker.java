package com.motiveschina.erp.framework.core.permission;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;

public interface ActionChecker<T extends Action> {

    boolean supports(AbstractDomainRoot entity);

    T authorize(AbstractDomainRoot entity);
}
