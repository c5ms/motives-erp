-- 移除收料单不需要的字段
ALTER TABLE material_purchase_receipt DROP COLUMN IF EXISTS receive_date;
ALTER TABLE material_purchase_receipt DROP COLUMN IF EXISTS receiver;
ALTER TABLE material_purchase_receipt DROP COLUMN IF EXISTS remark;