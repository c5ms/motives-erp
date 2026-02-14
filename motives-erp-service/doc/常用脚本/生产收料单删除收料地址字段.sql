-- 生产收料单删除收料地址字段
-- 执行前请备份数据库。

ALTER TABLE production_material_receipt DROP COLUMN receive_address;
