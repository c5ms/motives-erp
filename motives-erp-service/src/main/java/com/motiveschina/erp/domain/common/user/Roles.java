package com.motiveschina.erp.domain.common.user;

/**
 * 用户角色常量
 */
public final class Roles {

    /**
     * 系统管理员
     */
    public static final String ADMIN = "ADMIN";

    /**
     * 部门管理员
     */
    public static final String DEPARTMENT_ADMIN = "DEPARTMENT_ADMIN";

    /**
     * 普通用户
     */
    public static final String USER = "USER";

    /**
     * 财务人员
     */
    public static final String FINANCE = "FINANCE";

    /**
     * 采购人员
     */
    public static final String PURCHASE = "PURCHASE";

    /**
     * 销售人员
     */
    public static final String SALES = "SALES";

    /**
     * 生产人员
     */
    public static final String PRODUCTION = "PRODUCTION";

    /**
     * 仓库管理员
     */
    public static final String WAREHOUSE = "WAREHOUSE";

    /**
     * 质检人员
     */
    public static final String QUALITY = "QUALITY";

    private Roles() {
        // 防止实例化
    }
}
