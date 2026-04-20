package com.motiveschina.erp.framework.security;

import lombok.Data;

/**
 * 功能权限抽象
 * 
 * Permission 定义功能权限的结构：
 * - group: 权限分组（如 "大货订单"）
 * - code: 权限代码（如 "bulkOrder.create"），存储于 Role.permissions
 * - label: 权限名称（如 "创建"）
 */
@Data
public class Permission {

    private String group;
    private String code;
    private String label;

    public static Permission of(String group, String code, String label) {
        Permission permission = new Permission();
        permission.setGroup(group);
        permission.setCode(code);
        permission.setLabel(label);
        return permission;
    }

}