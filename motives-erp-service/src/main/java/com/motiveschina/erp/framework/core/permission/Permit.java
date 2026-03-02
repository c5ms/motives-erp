package com.motiveschina.erp.framework.core.permission;

import com.fasterxml.jackson.annotation.JsonValue;
import com.motiveschina.erp.framework.core.BusinessException;
import lombok.Data;

@Data
public class Permit {

    @JsonValue
    private boolean allow = true;

    private String denyReason;

    public static Permit allow() {
        return new Permit();
    }

    public static Permit allowWhen(boolean condition, String reason) {
        return condition ? allow() : deny(reason);
    }

    public static Permit deny(String message) {
        Permit permit = new Permit();
        permit.setAllow(false);
        permit.setDenyReason(message);
        return permit;
    }

    public static Permit deny() {
        Permit permit = new Permit();
        permit.setAllow(false);
        permit.setDenyReason("不可以执行此操作");
        return permit;
    }

    public void mustAllow() {
        if (this.allow) {
            return;
        }
        throw BusinessException.of(this.denyReason);
    }
}
