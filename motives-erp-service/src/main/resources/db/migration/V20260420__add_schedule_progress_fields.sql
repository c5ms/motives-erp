-- 添加订单排产进度字段
-- 已排产数量（排除已调厂状态）
-- 未排产数量

ALTER TABLE bulk_order 
ADD COLUMN scheduled_qty INT DEFAULT 0 COMMENT '已排产数量',
ADD COLUMN unscheduled_qty INT DEFAULT 0 COMMENT '未排产数量';

-- 初始化数据：根据现有排产数据计算已排产数量
UPDATE bulk_order o
SET scheduled_qty = (
    SELECT COALESCE(SUM(schedule_qty), 0)
    FROM production_schedule s
    WHERE s.bulk_order_id = o.id
    AND s.status != 'TRANSFERRED'
),
unscheduled_qty = total_quantity - (
    SELECT COALESCE(SUM(schedule_qty), 0)
    FROM production_schedule s
    WHERE s.bulk_order_id = o.id
    AND s.status != 'TRANSFERRED'
);