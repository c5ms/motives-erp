package com.motiveschina.erp.application.common;

import com.motiveschina.erp.framework.core.Permission;

/**
 * 功能权限（用于角色授权，与前端 Permission 一致）
 * 格式：主领域:子领域:动作
 */
public interface Permissions {
    // ==================== 系统管理 (System) ====================


    // ==================== 大货 (Bulk) ====================
    Permission BULK_ORDER_QUERY = Permission.of("大货订单", "bulkOrder.query", "查询");

}
