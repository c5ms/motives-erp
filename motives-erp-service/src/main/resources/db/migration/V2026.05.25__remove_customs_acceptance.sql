-- 删除关务受理相关表和字段

-- 1. 删除出口单的 customs_acceptance_id 字段
ALTER TABLE export_order DROP COLUMN IF EXISTS customs_acceptance_id;

-- 2. 删除成衣出货单的 customs_acceptance_id 字段
ALTER TABLE bulk_shipment DROP COLUMN IF EXISTS customs_acceptance_id;

-- 3. 删除物料出口单的 customs_acceptance_id 字段
ALTER TABLE material_export DROP COLUMN IF EXISTS customs_acceptance_id;

-- 4. 删除关务受理文件表的 customs_acceptance_id 字段（保留 export_order_id）
ALTER TABLE customs_acceptance_file DROP COLUMN IF EXISTS customs_acceptance_id;

-- 5. 删除关务受理表（数据已迁移到出口单）
DROP TABLE IF EXISTS customs_acceptance;

-- 6. 更新利润账表，添加 export_order_id 字段（如果不存在）
-- ALTER TABLE shipment_profit_ledger ADD COLUMN IF NOT EXISTS export_order_id BIGINT;

-- 7. 迁移利润账关联：从 customs_acceptance_id 迁移到 export_order_id
-- UPDATE shipment_profit_ledger spl
-- SET export_order_id = eo.id
-- FROM export_order eo
-- WHERE eo.customs_acceptance_id = spl.customs_acceptance_id;
