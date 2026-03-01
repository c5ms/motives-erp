package com.motiveschina.erp.framework.core.permission;

import cn.hutool.core.util.TypeUtil;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;

public abstract class AbstractPermissionAuthorizer<E extends AbstractDomainRoot, P extends Permission> implements PermissionAuthorizer<P> {

    @SuppressWarnings("unchecked")
    private Class<E> getClazz() {
        return (Class<E>) TypeUtil.getClass(TypeUtil.getTypeArgument(this.getClass(), 0));
    }

    @Override
    public boolean supports(AbstractDomainRoot entity) {
        return getClazz().isInstance(entity);
    }

    @Override
    public final P authorize(AbstractDomainRoot entity) {
        return doAuthorize(getClazz().cast(entity));
    }

    protected abstract P doAuthorize(E entity);
}
