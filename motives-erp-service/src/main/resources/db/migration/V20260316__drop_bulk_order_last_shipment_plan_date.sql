-- 删除大货订单表中的 last_shipment_plan_date 列
ALTER TABLE bulk_order DROP COLUMN IF EXISTS last_shipment_plan_date;
