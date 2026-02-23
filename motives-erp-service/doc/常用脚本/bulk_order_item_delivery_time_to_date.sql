-- 大货订单明细 delivery_time 改名为 delivery_date
ALTER TABLE bulk_order_item RENAME COLUMN delivery_time TO delivery_date;
