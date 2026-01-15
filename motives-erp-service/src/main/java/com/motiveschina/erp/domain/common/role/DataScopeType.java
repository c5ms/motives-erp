package com.motiveschina.erp.domain.common.role;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DataScopeType implements DomainEnum {
    /**
     * 全部数据权限
     */
    ALL,
    /**
     * 自定义数据权限
     */
    CUSTOM,
    /**
     * 部门数据权限
     */
    DEPT,
    /**
     * 部门及以下数据权限
     */
    DEPT_AND_CHILD,
    /**
     * 仅本人数据权限
     */
    SELF;
}
