-- 删除物料采购单季节字段
ALTER TABLE material_purchase_order DROP COLUMN IF EXISTS season;
