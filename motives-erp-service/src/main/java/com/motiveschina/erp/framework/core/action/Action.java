package com.motiveschina.erp.framework.core.action;

public interface Action {

    Action NONE = new None();

    final class None implements Action {
    }
}
