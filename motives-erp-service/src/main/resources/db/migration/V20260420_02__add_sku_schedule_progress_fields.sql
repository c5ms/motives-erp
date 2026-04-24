-- 添加 SKU 维度排产进度字段
-- 已排产数量（SKU维度）
-- 未排产数量（SKU维度）

ALTER TABLE bulk_order_item 
ADD COLUMN scheduled_qty INT DEFAULT 0 COMMENT '已排产数量（SKU维度）',
ADD COLUMN unscheduled_qty INT DEFAULT 0 COMMENT '未排产数量（SKU维度）';

-- 初始化数据：根据现有排产明细计算 SKU 维度排产数量
UPDATE bulk_order_item oi
SET scheduled_qty = (
    SELECT COALESCE(SUM(schedule_qty), 0)
    FROM production_schedule_item psi
    WHERE psi.bulk_order_item_id = oi.id
),
unscheduled_qty = total_quantity - (
    SELECT COALESCE(SUM(schedule_qty), 0)
    FROM production_schedule_item psi
    WHERE psi.bulk_order_item_id = oi.id
);