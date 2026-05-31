package com.motiveschina.erp.application.common;

import com.motiveschina.erp.framework.core.Permission;

/**
 * 功能权限（用于角色授权，与前端 Permission 一致）
 * 格式：主领域:子领域:动作
 */
public interface Permissions {
    // ==================== 基础 ====================
    Permission BULK_ORDER_SUBMIT = Permission.of("大货订单", "BulkOrder.submit", "提交");
}
