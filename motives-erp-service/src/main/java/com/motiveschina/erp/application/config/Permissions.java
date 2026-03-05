package com.motiveschina.erp.application.config;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class Permissions {

    // 功能权限（用于角色授权，与前端 Permission 一致）
    public static final String PERMISSION_ADMIN = "ADMIN";
    public static final String PERMISSION_MGMT = "MGMT";
    public static final String PERMISSION_DEV = "DEV";
    public static final String PERMISSION_BULK = "BULK";
    public static final String PERMISSION_TECH = "TECH";
    public static final String PERMISSION_SOURCING = "SOURCING";
    public static final String PERMISSION_PURCH = "PURCH";
    public static final String PERMISSION_PROD = "PROD";
    public static final String PERMISSION_QC = "QC";
    public static final String PERMISSION_WH = "WH";
    public static final String PERMISSION_SHIP = "SHIP";
    public static final String PERMISSION_DOCS = "DOCS";
    public static final String PERMISSION_FIN = "FIN";

}
