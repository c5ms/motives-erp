import {Permission} from "@/framework/util/Security.ts";

/** 应用内功能权限枚举（与后端 Permission 一致） */
export default {
  ADMIN: Permission.of("系统", "ADMIN", "超级管理"),

  bulkOrderCreate: Permission.of("大货订单", "bulkOrder.create", "创建"),
  bulkOrderEdit: Permission.of("大货订单", "bulkOrder.edit", "编辑"),
  bulkOrderDelete: Permission.of("大货订单", "bulkOrder.edit", "删除"),
  bulkOrderQuery: Permission.of("大货订单", "bulkOrder.query", "查询"),
  bulkOrderSubmit: Permission.of("大货订单", "bulkOrder.submit", "提交"),
  bulkShipmentCreate: Permission.of("走货计划", "bulkShipment.create", "创建"),
  bulkShipmentEdit: Permission.of("走货计划", "bulkShipment.edit", "编辑"),
  bulkShipmentDelete: Permission.of("走货计划", "bulkShipment.edit", "删除"),
};
