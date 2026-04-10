-- VAS BOM: SKU物料配置（2026-04-09）
-- 注意：项目当前未集成 Flyway/Liquibase，此文件用于人工执行/DBA评审。

-- 1) vas_bom 新增字段：SKU维度配置 + skus JSON
ALTER TABLE vas_bom ADD COLUMN config_by_order BOOLEAN DEFAULT FALSE;
ALTER TABLE vas_bom ADD COLUMN config_by_color BOOLEAN DEFAULT FALSE;
ALTER TABLE vas_bom ADD COLUMN config_by_size  BOOLEAN DEFAULT FALSE;
ALTER TABLE vas_bom ADD COLUMN skus JSON;

-- 2) vas_bom_item：改为关联 sku_code
ALTER TABLE vas_bom_item ADD COLUMN sku_code VARCHAR(200);

-- 3) 移除旧字段：bulk_order_item_id（如存在）
ALTER TABLE vas_bom_item DROP COLUMN IF EXISTS bulk_order_item_id;

-- 4) 索引
CREATE INDEX idx_vas_bom_item_sku_code ON vas_bom_item(sku_code);

