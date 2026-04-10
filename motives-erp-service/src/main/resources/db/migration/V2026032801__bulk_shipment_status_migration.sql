-- 走货计划状态迁移
-- 状态变更: SUBMITTED -> EFFECTIVE, COMPLETED -> SHIPPED
-- 移除 is_stocked 字段，用 SHIPPED 状态替代

-- 1. 先处理 is_stocked = true 的记录，将其状态改为 SHIPPED
UPDATE bulk_shipment 
SET status = 'SHIPPED' 
WHERE is_stocked = true AND status IN ('SUBMITTED', 'COMPLETED');

-- 2. 将 SUBMITTED 状态改为 EFFECTIVE
UPDATE bulk_shipment 
SET status = 'EFFECTIVE' 
WHERE status = 'SUBMITTED';

-- 3. 将 COMPLETED 状态改为 SHIPPED（未处理的）
UPDATE bulk_shipment 
SET status = 'SHIPPED' 
WHERE status = 'COMPLETED';

-- 4. 删除 is_stocked 列（如果需要）
-- ALTER TABLE bulk_shipment DROP COLUMN is_stocked;