package com.motiveschina.erp.domain.sys.user;

import java.util.Set;

public interface CurrentUser {

    long getId();

    long getDeptId();

    Set<String> getPurchaseResponsible();

    /**
     * 获取当前用户的采购角色ID集合
     * 管理员返回 null（表示不限制），普通用户返回其采购角色ID
     */
    Set<Long> getPurchaseRoleIds();

    /**
     * 判断当前用户是否可采购指定类型的物料
     *
     * @param identity 物料分类标识
     * @return true 标识允许
     */
    boolean isAllowPurchase(String identity);

    /**
     * 是否需要按采购角色过滤
     * 管理员和匿名用户不需要过滤
     */
    boolean shouldFilterByPurchaseRole();
}
