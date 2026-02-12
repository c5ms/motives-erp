-- 生产收料单：删除收料地址，添加供应商、物料类型
-- 执行前请备份数据库。
-- 若 receive_address 已删除可跳过第1行。

ALTER TABLE production_material_receipt DROP COLUMN receive_address;
ALTER TABLE production_material_receipt ADD COLUMN supplier_id BIGINT;
ALTER TABLE production_material_receipt ADD COLUMN material_category VARCHAR(20);
ALTER TABLE production_material_receipt ADD CONSTRAINT fk_receipt_supplier FOREIGN KEY (supplier_id) REFERENCES com_supplier(id);
