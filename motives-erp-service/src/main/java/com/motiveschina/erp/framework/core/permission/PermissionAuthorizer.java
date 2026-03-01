package com.motiveschina.erp.framework.core.permission;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;

public interface PermissionAuthorizer<T extends Permission> {

    boolean supports(AbstractDomainRoot entity);

    T authorize(AbstractDomainRoot entity);
}
