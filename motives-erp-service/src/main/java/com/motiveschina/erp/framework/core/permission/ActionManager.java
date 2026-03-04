package com.motiveschina.erp.framework.core.permission;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class ActionManager {

    private final List<ActionChecker<?>> authorizer;

    @SuppressWarnings("unchecked")
    public <T extends Action> T  getPermission(AbstractDomainRoot entity){
        for (ActionChecker<?> handler : authorizer) {
            if(  handler.supports( entity)){
                var result= handler.authorize(entity);
                return (T)result;
            }
        }
        return (T) Action.NONE;
    }

    public <T extends Action> T  getPermission(AbstractDomainRoot entity, Class<T> tClass){
        for (ActionChecker<?> handler : authorizer) {
            if(  handler.supports( entity)){
                var result= handler.authorize(entity);
                return tClass.cast( result);
            }
        }
        return tClass.cast(Action.NONE);
    }
}
