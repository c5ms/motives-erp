package com.motiveschina.erp.framework.core.permission;

public interface Action {

    Action NONE = new None();

    final class None implements Action {
    }
}
