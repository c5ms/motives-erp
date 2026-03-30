-- 添加 customer_id 列到 material_purchase_receipt 表
ALTER TABLE material_purchase_receipt ADD COLUMN customer_id BIGINT NULL;

-- 从关联的合同中复制客户ID
UPDATE material_purchase_receipt r
SET customer_id = c.customer_id
FROM material_purchase_contract c
WHERE r.contract_id = c.id;

-- 添加外键约束
ALTER TABLE material_purchase_receipt ADD CONSTRAINT fk_receipt_customer FOREIGN KEY (customer_id) REFERENCES customer(id);