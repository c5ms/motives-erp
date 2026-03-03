-- BulkOrder.scheduleStatus(enum) 改为 scheduleCompleted(boolean)
-- 执行前请确认已备份

-- 1. 新增列
ALTER TABLE bulk_order
ADD COLUMN IF NOT EXISTS schedule_completed BIT DEFAULT 0 COMMENT '排产是否已完成';

-- 2. 迁移数据：原 schedule_status = 'COMPLETED' 则 schedule_completed = 1
UPDATE bulk_order
SET schedule_completed = 1
WHERE schedule_status = 'COMPLETED';

-- 3. 删除旧列（若存在）
ALTER TABLE bulk_order
DROP COLUMN IF EXISTS schedule_status;
