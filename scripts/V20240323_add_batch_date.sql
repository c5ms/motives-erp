-- 收料记录添加批次日期字段
ALTER TABLE material_purchase_receipt_item ADD COLUMN batch_date DATE NULL;