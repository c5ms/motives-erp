-- 生产收料单、核料单状态枚举 REVOKED -> CANCELED 迁移
-- 执行前请备份数据

-- 生产收料单 status: REVOKED -> CANCELED
UPDATE production_material_receipt SET status = 'CANCELED' WHERE status = 'REVOKED';

-- 核料单新增 CANCELED 状态，无需迁移（原无 REVOKED）
