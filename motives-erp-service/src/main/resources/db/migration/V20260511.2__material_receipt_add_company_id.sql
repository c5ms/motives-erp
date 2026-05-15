-- MaterialReceipt 新增 company_id 冗余字段
-- 设计原则：下游继承上游的不可变一对一属性
-- MaterialReceipt.company 继承自 PurchaseOrder.company

-- 1. 添加 company_id 列
ALTER TABLE material_receipt ADD COLUMN company_id BIGINT;

-- 2. 添加外键约束
ALTER TABLE material_receipt 
ADD CONSTRAINT fk_material_receipt_company 
FOREIGN KEY (company_id) REFERENCES company(id);

-- 3. 数据迁移：填充已有数据的 company_id
UPDATE material_receipt mr
SET company_id = (
    SELECT po.company_id 
    FROM purchase_order po
    WHERE po.id = mr.purchase_order_id
)
WHERE mr.company_id IS NULL;

-- 4. 验证数据迁移结果（可选）
-- SELECT COUNT(*) FROM material_receipt WHERE company_id IS NULL;