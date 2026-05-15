-- Phase 0: MaterialBatch 新增 company_id 冗余字段
-- 设计原则：下游继承上游的不可变一对一属性
-- MaterialBatch.company 继承自 PurchaseOrder.company

-- 1. 添加 company_id 列
ALTER TABLE material_batch ADD COLUMN company_id BIGINT;

-- 2. 添加外键约束
ALTER TABLE material_batch 
ADD CONSTRAINT fk_material_batch_company 
FOREIGN KEY (company_id) REFERENCES company(id);

-- 3. 数据迁移：填充已有数据的 company_id
UPDATE material_batch mb
SET company_id = (
    SELECT po.company_id 
    FROM purchase_order_entry poe
    JOIN purchase_order po ON po.id = poe.purchase_order_id
    WHERE poe.id = mb.purchase_order_entry_id
)
WHERE mb.company_id IS NULL;

-- 4. 验证数据迁移结果（可选）
-- SELECT COUNT(*) FROM material_batch WHERE company_id IS NULL;