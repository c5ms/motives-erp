-- Material：新增起订量、生产周期
-- 执行前请备份。适用于 MySQL。

-- 起订量（与项目数量精度一致）
ALTER TABLE com_material ADD COLUMN minimum_order_quantity DECIMAL(18,8) NULL AFTER conversion_rate;

-- 生产周期（天）
ALTER TABLE com_material ADD COLUMN production_cycle_days INT NULL AFTER minimum_order_quantity;
