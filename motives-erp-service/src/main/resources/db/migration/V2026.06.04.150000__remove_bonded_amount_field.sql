-- 删除保税金额字段（简化业务，无需单独记录保税金额）
-- 业务背景：保税金额可通过合同单价 × 保税数量实时计算，无需持久化

ALTER TABLE material_bounded DROP COLUMN bonded_amount;