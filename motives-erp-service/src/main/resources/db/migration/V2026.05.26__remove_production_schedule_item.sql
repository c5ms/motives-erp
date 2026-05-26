-- 删除排产明细实体迁移脚本
-- 目的：全额排产后，ProductionScheduleItem 实体无存在必要

-- 1. 为 bulk_order_item 添加 delivered_qty 字段
ALTER TABLE bulk_order_item 
    ADD COLUMN delivered_qty INT DEFAULT 0 COMMENT '已走货数量';

-- 2. 迁移数据：从 production_schedule_item 复制 delivered_qty 到 bulk_order_item
UPDATE bulk_order_item boi
SET delivered_qty = COALESCE(
    (SELECT psi.delivered_qty 
     FROM production_schedule_item psi 
     WHERE psi.bulk_order_item_id = boi.id),
    0
);

-- 3. 迁移物料需求关联：从 production_schedule_item_id 到 bulk_order_item_id
UPDATE material_request_item mri
SET bulk_order_item_id = (
    SELECT psi.bulk_order_item_id 
    FROM production_schedule_item psi 
    WHERE psi.id = mri.production_schedule_item_id
)
WHERE mri.production_schedule_item_id IS NOT NULL
  AND mri.bulk_order_item_id IS NULL;

-- 4. 删除 material_request_item 的 production_schedule_item_id 字段
ALTER TABLE material_request_item 
    DROP COLUMN production_schedule_item_id;

-- 5. 删除 production_schedule_item 表
DROP TABLE IF EXISTS production_schedule_item;
