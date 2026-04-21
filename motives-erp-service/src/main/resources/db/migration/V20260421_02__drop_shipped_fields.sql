-- 删除废弃字段：MaterialPurchaseSchedule.shippedQty 和 isShipped
ALTER TABLE material_purchase_schedule DROP COLUMN shipped_qty;
ALTER TABLE material_purchase_schedule DROP COLUMN is_shipped;