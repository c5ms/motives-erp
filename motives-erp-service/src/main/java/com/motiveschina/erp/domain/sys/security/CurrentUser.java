package com.motiveschina.erp.domain.sys.security;

import java.util.Set;

public interface CurrentUser {

    long getId();

    long getDeptId();

    Set<String> getPurchaseResponsible();

    /**
     * 判断当前用户是否可采购指定类型的物料
     *
     * @param identity 物料分类标识
     * @return true 标识允许
     */
    boolean isAllowPurchase(String identity);
}
