-- ============================================================
-- 数据库迁移脚本: CustomsDeclaration → CustomsAcceptance
-- 业务名称: 报关受理 → 关务受理单
-- 创建时间: 2025-05-18
-- ============================================================

-- 注意: 执行前请备份数据库

-- 1. 重命名主表
ALTER TABLE customs_declaration RENAME TO customs_acceptance;

-- 2. 重命名关联表
ALTER TABLE customs_declaration_file RENAME TO customs_acceptance_file;

-- 3. 重命名外键列 (shipment_order 表)
ALTER TABLE shipment_order CHANGE customs_declaration_id customs_acceptance_id BIGINT;

-- 4. 重命名外键列 (bulk_shipment 表)
ALTER TABLE bulk_shipment CHANGE customs_declaration_id customs_acceptance_id BIGINT;

-- 5. 重命名外键列 (material_shipment 表)
ALTER TABLE material_shipment CHANGE customs_declaration_id customs_acceptance_id BIGINT;

-- 6. 重命名外键列 (customs_acceptance_file 表)
ALTER TABLE customs_acceptance_file CHANGE customs_declaration_id customs_acceptance_id BIGINT NOT NULL;

-- ============================================================
-- 验证脚本 (执行后检查)
-- ============================================================

-- 验证表是否重命名成功
-- SELECT COUNT(*) FROM customs_acceptance;
-- SELECT COUNT(*) FROM customs_acceptance_file;

-- 验证列是否重命名成功
-- SELECT customs_acceptance_id FROM shipment_order LIMIT 1;
-- SELECT customs_acceptance_id FROM bulk_shipment LIMIT 1;
-- SELECT customs_acceptance_id FROM material_shipment LIMIT 1;
-- SELECT customs_acceptance_id FROM customs_acceptance_file LIMIT 1;
