-- BulkOrder: schedule_completed/production_completed(BIT) 改为 schedule_status/production_status(CompleteStatus 枚举)
-- 执行前请确认已备份

-- 1. 新增列（若不存在）
ALTER TABLE bulk_order
ADD COLUMN IF NOT EXISTS schedule_status VARCHAR(20) NULL COMMENT '排产完成状态:PENDING/ONGOING/COMPLETED',
ADD COLUMN IF NOT EXISTS production_status VARCHAR(20) NULL COMMENT '生产完成状态:PENDING/ONGOING/COMPLETED';

-- 2. 迁移数据
UPDATE bulk_order SET schedule_status = CASE WHEN schedule_completed = 1 THEN 'COMPLETED' ELSE 'PENDING' END WHERE schedule_status IS NULL;
UPDATE bulk_order SET production_status = CASE WHEN production_completed = 1 THEN 'COMPLETED' ELSE 'PENDING' END WHERE production_status IS NULL;

-- 3. 删除旧列（若存在）
ALTER TABLE bulk_order DROP COLUMN IF EXISTS schedule_completed;
ALTER TABLE bulk_order DROP COLUMN IF EXISTS production_completed;
