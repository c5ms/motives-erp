package com.motiveschina.erp.framework.core.action;

import org.apache.xmlbeans.impl.xb.xsdschema.All;

import com.fasterxml.jackson.annotation.JsonValue;
import com.motiveschina.erp.framework.core.BusinessException;
import lombok.Data;

@Data
public class Allow {

    @JsonValue
    private boolean allow = true;

    private String denyReason;

    public static Allow allow() {
        return new Allow();
    }

    public static Allow denyWhen(boolean condition, String reason) {
        return condition ? deny(reason) : allow();
    }

    public static Allow allowWhen(boolean condition, String reason) {
        return condition ? allow() : deny(reason);
    }

    public static Allow deny(String message) {
        Allow allow = new Allow();
        allow.setAllow(false);
        allow.setDenyReason(message);
        return allow;
    }

    public static Allow deny() {
        Allow allow = new Allow();
        allow.setAllow(false);
        allow.setDenyReason("不可以执行此操作");
        return allow;
    }

    public Allow allowWhen(boolean condition) {
        return condition ? allow() : deny();
    }

    public Allow denyWhen(boolean condition) {
        return condition ? deny() : allow();
    }

    public void mustAllow() {
        if (this.allow) {
            return;
        }
        throw BusinessException.of(this.denyReason);
    }
}
