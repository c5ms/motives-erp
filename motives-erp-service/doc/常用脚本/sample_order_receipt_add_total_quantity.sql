-- 签收单增加总件数字段 (MySQL)，若表已存在则执行
ALTER TABLE sample_order_receipt ADD COLUMN total_quantity INT NULL;
