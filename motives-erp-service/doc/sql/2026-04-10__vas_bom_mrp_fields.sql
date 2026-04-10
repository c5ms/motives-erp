-- 添加MRP计算标记字段
ALTER TABLE vas_bom ADD COLUMN mrp_dirty BOOLEAN DEFAULT TRUE;
ALTER TABLE vas_bom ADD COLUMN mrp_calculated_at DATETIME;

-- 已存在的记录设置为需要计算
UPDATE vas_bom SET mrp_dirty = TRUE WHERE mrp_dirty IS NULL;