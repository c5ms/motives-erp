-- Phase 6: 数据库迁移 - 删除责任方字段 + 进度状态值迁移

-- 1. 删除 material_receipt 表的责任方字段
ALTER TABLE material_receipt DROP COLUMN IF EXISTS shipment_responsibility;
ALTER TABLE material_receipt DROP COLUMN IF EXISTS customs_responsibility;

-- 2. 修改出运进度状态值（NA → NONE）
UPDATE material_batch SET shipment_progress = 'NONE' WHERE shipment_progress = 'NA';

-- 3. 修改报关进度状态值（NA → NONE）
UPDATE material_batch SET customs_progress = 'NONE' WHERE customs_progress = 'NA';

-- 4. 迁移历史数据：shipment_progress = PENDING → ONGOING（已在出运委托中）
UPDATE material_batch SET shipment_progress = 'ONGOING' WHERE shipment_progress = 'PENDING' AND material_shipment_id IS NOT NULL;

-- 5. 迁移历史数据：shipment_progress = PENDING → NONE（未在出运委托中）
UPDATE material_batch SET shipment_progress = 'NONE' WHERE shipment_progress = 'PENDING' AND material_shipment_id IS NULL;

-- 6. 迁移历史数据：customs_progress = PENDING → NONE
UPDATE material_batch SET customs_progress = 'NONE' WHERE customs_progress = 'PENDING';