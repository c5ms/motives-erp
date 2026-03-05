package com.motiveschina.erp.application.config;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class Permissions {

    // 功能权限（用于角色授权，与前端 Permission 一致）

    public static final String BULK_ORDER_CREATE = "bulk_order:create";
    public static final String BULK_ORDER_EDIT = "bulk_order:edit";
}
