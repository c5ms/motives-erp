-- =====================================================
-- 数据库迁移脚本：MaterialShipment 添加 shipment_order_id 字段
-- 生成时间：2026-05-26
-- 说明：MaterialShipment 直接关联 ShipmentOrder，不再通过 ExportOrder 间接关联
-- =====================================================

-- 注意：执行前请备份数据库！

-- =====================================================
-- 第一步：material_export 表新增字段
-- =====================================================

-- 出运单ID，物料出运必须关联出运单
ALTER TABLE material_export 
    ADD COLUMN IF NOT EXISTS shipment_order_id BIGINT NULL COMMENT '出运单ID';

-- =====================================================
-- 第二步：创建索引
-- =====================================================

CREATE INDEX IF NOT EXISTS idx_material_export_shipment_order ON material_export(shipment_order_id);

-- =====================================================
-- 第三步：历史数据迁移
-- =====================================================

-- 规则：从 export_order 关联获取 shipment_order_id
UPDATE material_export me
INNER JOIN export_order eo ON me.export_order_id = eo.id
SET me.shipment_order_id = eo.shipment_order_id
WHERE me.export_order_id IS NOT NULL
  AND me.shipment_order_id IS NULL;

-- =====================================================
-- 第四步：设置字段为非空（数据迁移完成后）
-- =====================================================

-- 注意：确保所有历史数据都已迁移后再执行此步骤
-- 如果存在 export_order_id 为 NULL 但 shipment_order_id 也为 NULL 的数据，需要先处理
ALTER TABLE material_export 
    MODIFY COLUMN shipment_order_id BIGINT NOT NULL COMMENT '出运单ID';

-- =====================================================
-- 验证脚本
-- =====================================================

-- 验证新增字段是否存在
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_COMMENT 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 'material_export' 
  AND COLUMN_NAME = 'shipment_order_id';

-- 验证索引是否存在
SELECT INDEX_NAME, COLUMN_NAME 
FROM information_schema.STATISTICS 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 'material_export'
  AND INDEX_NAME = 'idx_material_export_shipment_order';

-- 验证数据迁移结果
SELECT 
    COUNT(*) AS total_records,
    SUM(CASE WHEN shipment_order_id IS NOT NULL THEN 1 ELSE 0 END) AS with_shipment_order,
    SUM(CASE WHEN export_order_id IS NOT NULL THEN 1 ELSE 0 END) AS with_export_order
FROM material_export;

-- 验证历史数据迁移情况
SELECT 
    '数据迁移' AS migration_type,
    COUNT(*) AS total_with_export_order,
    SUM(CASE WHEN shipment_order_id IS NOT NULL THEN 1 ELSE 0 END) AS migrated_to_shipment_order
FROM material_export 
WHERE export_order_id IS NOT NULL;

-- 验证是否存在未迁移的数据（export_order_id 不为空但 shipment_order_id 为空）
SELECT 
    '未迁移数据' AS check_type,
    COUNT(*) AS count
FROM material_export 
WHERE export_order_id IS NOT NULL 
  AND shipment_order_id IS NULL;

-- =====================================================
-- 回滚脚本（如需回滚）
-- =====================================================

/*
-- 1. 删除索引
DROP INDEX IF EXISTS idx_material_export_shipment_order ON material_export;

-- 2. 删除字段
ALTER TABLE material_export DROP COLUMN IF EXISTS shipment_order_id;
*/
