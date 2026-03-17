-- 盘点明细只保留 stock_id，删除旧 inventory_id
ALTER TABLE inventory_collate_order_item DROP COLUMN IF EXISTS inventory_id;
