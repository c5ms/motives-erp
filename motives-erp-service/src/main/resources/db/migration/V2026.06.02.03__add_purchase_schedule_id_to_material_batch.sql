-- 为 MaterialBatch 表添加 purchase_schedule_id 列，用于一键入库功能
ALTER TABLE material_batch ADD COLUMN purchase_schedule_id BIGINT;