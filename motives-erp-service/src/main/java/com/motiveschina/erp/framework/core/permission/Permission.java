package com.motiveschina.erp.framework.core.permission;

public interface Permission {

    Permission UNKNOWN = new None();

    final class None implements Permission {
    }
}
