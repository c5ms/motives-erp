-- 删除 MaterialImport 和 ImportOrder 的重量/体积/件数字段

-- 删除 MaterialImport 表的字段
ALTER TABLE material_import DROP COLUMN IF EXISTS total_gross_weight;
ALTER TABLE material_import DROP COLUMN IF EXISTS total_net_weight;
ALTER TABLE material_import DROP COLUMN IF EXISTS total_volume;
ALTER TABLE material_import DROP COLUMN IF EXISTS total_packages;

-- 删除 ImportOrder 表的汇总字段
ALTER TABLE import_order DROP COLUMN IF EXISTS total_gross_weight;
ALTER TABLE import_order DROP COLUMN IF EXISTS total_net_weight;
ALTER TABLE import_order DROP COLUMN IF EXISTS total_volume;