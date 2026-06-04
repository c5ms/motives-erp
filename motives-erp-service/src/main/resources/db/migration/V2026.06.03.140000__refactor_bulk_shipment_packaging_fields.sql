-- 删除包装信息字段
ALTER TABLE bulk_shipment DROP COLUMN gross_weight;
ALTER TABLE bulk_shipment DROP COLUMN net_weight;
ALTER TABLE bulk_shipment DROP COLUMN hanging_method;
ALTER TABLE bulk_shipment DROP COLUMN carton_type;

-- 添加报关信息字段
ALTER TABLE bulk_shipment ADD COLUMN hs_code VARCHAR(50);