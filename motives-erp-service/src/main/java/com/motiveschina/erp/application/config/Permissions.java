package com.motiveschina.erp.application.config;

import com.motiveschina.erp.framework.security.Permission;

/**
 * 功能权限（用于角色授权，与前端 Permission 一致）
 * 格式：主领域:子领域:动作
 */
public interface Permissions {
    // ==================== 系统管理 (System) ====================


    // ==================== 大货 (Bulk) ====================
    Permission BULK_ORDER_CREATE = Permission.of("大货订单", "bulkOrder.create", "创建");
    Permission BULK_ORDER_EDIT = Permission.of("大货订单", "bulkOrder.edit", "编辑");
    Permission BULK_ORDER_DELETE = Permission.of("大货订单", "bulkOrder.edit", "删除");
    Permission BULK_ORDER_QUERY = Permission.of("大货订单", "bulkOrder.query", "查询");
    Permission BULK_ORDER_SUBMIT = Permission.of("大货订单", "bulkOrder.submit", "提交");

    Permission BULK_SHIPMENT_CREATE = Permission.of("走货计划", "bulkShipment.create", "创建");
    Permission BULK_SHIPMENT_EDIT = Permission.of("走货计划", "bulkShipment.edit", "编辑");

}
