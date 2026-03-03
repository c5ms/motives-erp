-- 为 bulk_order 增加排产预计金额字段
-- 执行前请确认已备份

ALTER TABLE bulk_order
ADD COLUMN IF NOT EXISTS scheduled_amount DECIMAL(19, 4) NULL COMMENT '排产预计金额';
