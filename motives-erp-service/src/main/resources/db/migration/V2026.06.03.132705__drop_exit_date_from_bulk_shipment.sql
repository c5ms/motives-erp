-- 删除成衣出厂日字段（exit_date）
-- 业务不再需要此字段，ship_date（出货日期）已满足业务需求
ALTER TABLE bulk_shipment DROP COLUMN IF EXISTS exit_date;