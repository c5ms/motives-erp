-- Material：新增客户属性（可选）
-- 执行前请备份。适用于 MySQL。

ALTER TABLE com_material ADD COLUMN customer_id BIGINT NULL AFTER supplier_id;
ALTER TABLE com_material ADD CONSTRAINT fk_material_customer FOREIGN KEY (customer_id) REFERENCES com_customer(id);
