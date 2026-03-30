-- 采购收料优化：合同与收料一对一关系
-- 1. 合同表添加收料单外键
ALTER TABLE material_purchase_contract ADD COLUMN receipt_id BIGINT NULL;

-- 2. 迁移现有数据：合同已有生效收料单的设置关联（取最早的一个）
UPDATE material_purchase_contract c 
SET receipt_id = (
    SELECT MIN(r.id) 
    FROM material_purchase_receipt r 
    WHERE r.contract_id = c.id AND r.status = 'EFFECTIVE'
) 
WHERE EXISTS (
    SELECT 1 FROM material_purchase_receipt r WHERE r.contract_id = c.id AND r.status = 'EFFECTIVE'
);

-- 3. 添加外键约束
ALTER TABLE material_purchase_contract 
ADD CONSTRAINT fk_contract_receipt FOREIGN KEY (receipt_id) REFERENCES material_purchase_receipt(id);

-- 4. 清理收料条目的 is_final 字段（可选，JPA 会自动处理）
-- ALTER TABLE material_purchase_receipt_item DROP COLUMN is_final;

-- 注意：
-- - isCompleted 字段已存在于 material_purchase_contract_entry 表
-- - 收料完成状态现在由用户手动标记在合同条目上