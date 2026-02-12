-- 生产和料单重构：ProductionMaterialOrder -> ProductionMaterialReturn（用于生产之后核算余料）
-- 执行前请备份数据库。

-- 1. 表重命名
ALTER TABLE production_material_order RENAME TO production_material_return;
ALTER TABLE production_material_order_item RENAME TO production_material_return_item;

-- 2. 子表外键列重命名
-- MySQL:
ALTER TABLE production_material_return_item CHANGE COLUMN production_material_order_id production_material_return_id BIGINT;
-- PostgreSQL: ALTER TABLE production_material_return_item RENAME COLUMN production_material_order_id TO production_material_return_id;

-- 3. （可选）和料单提交功能：若表已存在且无 actual_consumed_qty 列则执行
-- MySQL: ALTER TABLE production_material_return_item ADD COLUMN actual_consumed_qty DECIMAL(19,6) DEFAULT 0;
-- PostgreSQL: ALTER TABLE production_material_return_item ADD COLUMN actual_consumed_qty DECIMAL(19,6) DEFAULT 0;
