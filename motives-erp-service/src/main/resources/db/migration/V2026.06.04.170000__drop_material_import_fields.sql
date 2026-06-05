-- 删除 MaterialImport 表的字段
-- 删除 HS编码、品牌、国内产地、汇率字段

ALTER TABLE material_import DROP COLUMN IF EXISTS hs_code;
ALTER TABLE material_import DROP COLUMN IF EXISTS brand;
ALTER TABLE material_import DROP COLUMN IF EXISTS inland_origin;
ALTER TABLE material_import DROP COLUMN IF EXISTS exchange_rate;