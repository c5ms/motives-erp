import {Security} from "@/framework/util/security.ts";

/** 应用内功能权限枚举（与后端 Permission 一致） */
export default {
  ADMIN: Security.of("系统", "ADMIN", "基础管理"),

  BULK_ORDER_CREATE: Security.of("大货订单", "bulkOrder.create", "创建"),
  BULK_ORDER_EDIT: Security.of("大货订单", "bulkOrder.edit", "编辑"),
  BULK_ORDER_DELETE: Security.of("大货订单", "bulkOrder.edit", "删除"),
  BULK_ORDER_QUERY: Security.of("大货订单", "bulkOrder.query", "查询"),
  BULK_ORDER_SUBMIT: Security.of("大货订单", "bulkOrder.submit", "提交"),
  BULK_SHIPMENT_CREATE: Security.of("走货计划", "bulkShipment.create", "创建"),
  BULK_SHIPMENT_EDIT: Security.of("走货计划", "bulkShipment.edit", "编辑"),
  BULK_SHIPMENT_DELETE: Security.of("走货计划", "bulkShipment.edit", "删除"),
};
