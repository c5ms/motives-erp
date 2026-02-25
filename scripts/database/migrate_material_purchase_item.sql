-- 物料采购计划表字段重命名
-- 执行时间：2026-02-25

-- 1. schedule_qty 改名为 quantity
ALTER TABLE material_purchase_item CHANGE COLUMN schedule_qty quantity DECIMAL(19,6) COMMENT '采购数量';

-- 2. 删除 schedule_amount 字段
ALTER TABLE material_purchase_item DROP COLUMN schedule_amount;

-- 3. contract_quantity 保留，但更新注释
ALTER TABLE material_purchase_item MODIFY COLUMN contract_quantity DECIMAL(19,6) COMMENT '合同数量，跟采购数量一致';
