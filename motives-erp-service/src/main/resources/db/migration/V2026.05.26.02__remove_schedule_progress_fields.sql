-- 删除排产进度字段迁移脚本
-- 目的：全额排产后，scheduledQty 和 unscheduledQty 字段无意义

-- 1. 删除 bulk_order_item 表的排产进度字段
ALTER TABLE bulk_order_item DROP COLUMN scheduled_qty;
ALTER TABLE bulk_order_item DROP COLUMN unscheduled_qty;

-- 2. 删除 bulk_order 表的排产进度字段
ALTER TABLE bulk_order DROP COLUMN scheduled_qty;
ALTER TABLE bulk_order DROP COLUMN unscheduled_qty;
