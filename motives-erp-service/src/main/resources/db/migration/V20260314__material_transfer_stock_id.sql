-- 物料调拨计划关联库存 v2（调拨来源）
ALTER TABLE material_transfer ADD COLUMN stock_id BIGINT NULL;
