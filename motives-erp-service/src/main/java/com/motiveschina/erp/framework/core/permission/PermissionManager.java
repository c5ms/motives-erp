package com.motiveschina.erp.framework.core.permission;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class PermissionManager {

    private final List<PermissionAuthorizer<?>> authorizer;

    @SuppressWarnings("unchecked")
    public <T extends Permission> T  getPermission(AbstractDomainRoot entity){
        for (PermissionAuthorizer<?> handler : authorizer) {
            if(  handler.supports( entity)){
                var result= handler.authorize(entity);
                return (T)result;
            }
        }
        return (T) Permission.UNKNOWN;
    }

    public <T extends Permission> T  getPermission(AbstractDomainRoot entity,Class<T> tClass){
        for (PermissionAuthorizer<?> handler : authorizer) {
            if(  handler.supports( entity)){
                var result= handler.authorize(entity);
                return tClass.cast( result);
            }
        }
        return tClass.cast(Permission.UNKNOWN);
    }
}
