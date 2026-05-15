-- 添加 receive_status 字段到 material_receipt 表
-- 用于记录收料状态：PENDING（待收料）、RECEIVED（已收料）

-- 1. 添加 receive_status 列
ALTER TABLE material_receipt ADD COLUMN IF NOT EXISTS receive_status VARCHAR(20) DEFAULT 'PENDING';

-- 2. 存量数据迁移
-- 规则：status = COMPLETED 的记录，设置 receive_status = 'RECEIVED'，并将 status 改为 'EFFECTIVE'
UPDATE material_receipt
SET receive_status = 'RECEIVED',
    status = 'EFFECTIVE'
WHERE status = 'COMPLETED';

-- 规则：status != COMPLETED 的记录，保持 receive_status = 'PENDING'（默认值已设置，无需更新）