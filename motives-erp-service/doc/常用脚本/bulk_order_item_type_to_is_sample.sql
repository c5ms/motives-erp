-- 订单明细 type 迁移为 is_sample
-- 执行前请备份数据
ALTER TABLE bulk_order_item ADD COLUMN is_sample BOOLEAN DEFAULT FALSE;
UPDATE bulk_order_item SET is_sample = (type = 'SAMPLE') WHERE type IS NOT NULL;
ALTER TABLE bulk_order_item DROP COLUMN type;
