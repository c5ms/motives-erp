-- 生产收料单仅支持生产领料，取消收料类型（原 FACTORY/WAREHOUSE）
-- 执行前请备份数据库。

ALTER TABLE production_material_receipt DROP COLUMN type;
