-- 收料单领域重构：MaterialReceipt -> ProductionMaterialReceipt
-- 执行前请备份数据库；若使用 JPA ddl-auto=update 则仅需执行 2、3、4 以迁移已有数据。

-- 1. 表重命名
ALTER TABLE material_receipt RENAME TO production_material_receipt;
ALTER TABLE material_receipt_item RENAME TO production_material_receipt_item;

-- 2. inventory 表关联列重命名（InventoryCtx 嵌入字段）
-- MySQL:
ALTER TABLE inventory CHANGE COLUMN rel_material_receipt_id rel_production_material_receipt_id BIGINT;
ALTER TABLE inventory CHANGE COLUMN rel_material_receipt_item_id rel_production_material_receipt_item_id BIGINT;
-- PostgreSQL 请使用: ALTER TABLE inventory RENAME COLUMN rel_material_receipt_id TO rel_production_material_receipt_id; 及 RENAME COLUMN rel_material_receipt_item_id TO rel_production_material_receipt_item_id;

-- 3. serial 表：单号类型枚举迁移
UPDATE serial SET no_type = 'PRODUCTION_MATERIAL_RECEIPT' WHERE no_type = 'MATERIAL_RECEIPT';
