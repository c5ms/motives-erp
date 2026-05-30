-- =====================================================
-- 数据库迁移脚本：出运单三方表达重构
-- 生成时间：2026-05-26
-- 说明：shipment_order 表新增卖方、买方、收货方字段，迁移历史数据
-- =====================================================

-- 注意：执行前请备份数据库！

-- =====================================================
-- 第一步：shipment_order 表新增字段
-- =====================================================

-- 卖方ID（出货账户）
ALTER TABLE shipment_order 
    ADD COLUMN IF NOT EXISTS company_id BIGINT NULL COMMENT '卖方ID（出货账户）';

-- 买方类型和买方ID
ALTER TABLE shipment_order 
    ADD COLUMN IF NOT EXISTS buyer_type VARCHAR(20) NULL COMMENT '买方类型（CUSTOMER/COMPANY/FACTORY）';

ALTER TABLE shipment_order 
    ADD COLUMN IF NOT EXISTS buyer_customer_id BIGINT NULL COMMENT '买方客户ID';

ALTER TABLE shipment_order 
    ADD COLUMN IF NOT EXISTS buyer_company_id BIGINT NULL COMMENT '买方主体ID';

ALTER TABLE shipment_order 
    ADD COLUMN IF NOT EXISTS buyer_factory_id BIGINT NULL COMMENT '买方工厂ID';

-- 收货方类型和收货方ID
ALTER TABLE shipment_order 
    ADD COLUMN IF NOT EXISTS consignee_type VARCHAR(20) NULL COMMENT '收货方类型（CUSTOMER/FACTORY）';

ALTER TABLE shipment_order 
    ADD COLUMN IF NOT EXISTS consignee_customer_id BIGINT NULL COMMENT '收货方客户ID';

ALTER TABLE shipment_order 
    ADD COLUMN IF NOT EXISTS consignee_factory_id BIGINT NULL COMMENT '收货方工厂ID';

-- =====================================================
-- 第二步：创建索引
-- =====================================================

CREATE INDEX IF NOT EXISTS idx_shipment_order_company ON shipment_order(company_id);
CREATE INDEX IF NOT EXISTS idx_shipment_order_buyer_customer ON shipment_order(buyer_customer_id);
CREATE INDEX IF NOT EXISTS idx_shipment_order_buyer_company ON shipment_order(buyer_company_id);
CREATE INDEX IF NOT EXISTS idx_shipment_order_buyer_factory ON shipment_order(buyer_factory_id);
CREATE INDEX IF NOT EXISTS idx_shipment_order_consignee_customer ON shipment_order(consignee_customer_id);
CREATE INDEX IF NOT EXISTS idx_shipment_order_consignee_factory ON shipment_order(consignee_factory_id);

-- =====================================================
-- 第三步：历史数据迁移
-- =====================================================

-- 规则：假设历史数据买方类型为 CUSTOMER，将 customer_id 迁移到 buyer_customer_id
UPDATE shipment_order 
SET buyer_customer_id = customer_id,
    buyer_type = 'CUSTOMER'
WHERE customer_id IS NOT NULL 
  AND buyer_customer_id IS NULL 
  AND buyer_type IS NULL;

-- 规则：假设历史数据收货方类型为 FACTORY，将 receive_factory_id 迁移到 consignee_factory_id
UPDATE shipment_order 
SET consignee_factory_id = receive_factory_id,
    consignee_type = 'FACTORY'
WHERE receive_factory_id IS NOT NULL 
  AND consignee_factory_id IS NULL 
  AND consignee_type IS NULL;

-- 规则：company_id 需要根据业务逻辑设置
-- 注意：此处需要根据实际业务逻辑补充 company_id 的迁移规则
-- 示例：如果 company_id 可以从关联的 bulk_order 获取
-- UPDATE shipment_order so
-- INNER JOIN shipment_order_good sog ON sog.shipment_order_id = so.id
-- INNER JOIN bulk_order_item boi ON boi.id = sog.source_id
-- INNER JOIN bulk_order bo ON bo.id = boi.bulk_order_id
-- SET so.company_id = bo.company_id
-- WHERE so.company_id IS NULL;

-- =====================================================
-- 第四步：移除旧字段（可选，建议保留过渡期）
-- =====================================================

-- 注意：以下字段删除操作建议在确认迁移成功后手动执行
-- 当前脚本保留这些字段以便过渡期使用

-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS customer_id;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS receive_factory_id;

-- =====================================================
-- 验证脚本
-- =====================================================

-- 验证新增字段是否存在
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_COMMENT 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 'shipment_order' 
  AND COLUMN_NAME IN (
    'company_id', 
    'buyer_type', 
    'buyer_customer_id', 
    'buyer_company_id', 
    'buyer_factory_id',
    'consignee_type', 
    'consignee_customer_id', 
    'consignee_factory_id'
  )
ORDER BY ORDINAL_POSITION;

-- 验证索引是否存在
SELECT INDEX_NAME, COLUMN_NAME 
FROM information_schema.STATISTICS 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 'shipment_order'
  AND INDEX_NAME IN (
    'idx_shipment_order_company',
    'idx_shipment_order_buyer_customer',
    'idx_shipment_order_buyer_company',
    'idx_shipment_order_buyer_factory',
    'idx_shipment_order_consignee_customer',
    'idx_shipment_order_consignee_factory'
  )
ORDER BY INDEX_NAME, SEQ_IN_INDEX;

-- 验证数据迁移结果
SELECT 
    COUNT(*) AS total_orders,
    SUM(CASE WHEN company_id IS NOT NULL THEN 1 ELSE 0 END) AS with_company,
    SUM(CASE WHEN buyer_type IS NOT NULL THEN 1 ELSE 0 END) AS with_buyer_type,
    SUM(CASE WHEN buyer_customer_id IS NOT NULL THEN 1 ELSE 0 END) AS with_buyer_customer,
    SUM(CASE WHEN buyer_company_id IS NOT NULL THEN 1 ELSE 0 END) AS with_buyer_company,
    SUM(CASE WHEN buyer_factory_id IS NOT NULL THEN 1 ELSE 0 END) AS with_buyer_factory,
    SUM(CASE WHEN consignee_type IS NOT NULL THEN 1 ELSE 0 END) AS with_consignee_type,
    SUM(CASE WHEN consignee_customer_id IS NOT NULL THEN 1 ELSE 0 END) AS with_consignee_customer,
    SUM(CASE WHEN consignee_factory_id IS NOT NULL THEN 1 ELSE 0 END) AS with_consignee_factory
FROM shipment_order;

-- 验证历史数据迁移情况
SELECT 
    '买方迁移' AS migration_type,
    COUNT(*) AS total_with_customer_id,
    SUM(CASE WHEN buyer_customer_id IS NOT NULL THEN 1 ELSE 0 END) AS migrated_to_buyer_customer,
    SUM(CASE WHEN buyer_type = 'CUSTOMER' THEN 1 ELSE 0 END) AS with_buyer_type_customer
FROM shipment_order 
WHERE customer_id IS NOT NULL

UNION ALL

SELECT 
    '收货方迁移' AS migration_type,
    COUNT(*) AS total_with_receive_factory_id,
    SUM(CASE WHEN consignee_factory_id IS NOT NULL THEN 1 ELSE 0 END) AS migrated_to_consignee_factory,
    SUM(CASE WHEN consignee_type = 'FACTORY' THEN 1 ELSE 0 END) AS with_consignee_type_factory
FROM shipment_order 
WHERE receive_factory_id IS NOT NULL;

-- =====================================================
-- 回滚脚本（如需回滚）
-- =====================================================

/*
-- 1. 删除新增字段
ALTER TABLE shipment_order DROP COLUMN IF EXISTS company_id;
ALTER TABLE shipment_order DROP COLUMN IF EXISTS buyer_type;
ALTER TABLE shipment_order DROP COLUMN IF EXISTS buyer_customer_id;
ALTER TABLE shipment_order DROP COLUMN IF EXISTS buyer_company_id;
ALTER TABLE shipment_order DROP COLUMN IF EXISTS buyer_factory_id;
ALTER TABLE shipment_order DROP COLUMN IF EXISTS consignee_type;
ALTER TABLE shipment_order DROP COLUMN IF EXISTS consignee_customer_id;
ALTER TABLE shipment_order DROP COLUMN IF EXISTS consignee_factory_id;

-- 2. 删除索引
DROP INDEX IF EXISTS idx_shipment_order_company ON shipment_order;
DROP INDEX IF EXISTS idx_shipment_order_buyer_customer ON shipment_order;
DROP INDEX IF EXISTS idx_shipment_order_buyer_company ON shipment_order;
DROP INDEX IF EXISTS idx_shipment_order_buyer_factory ON shipment_order;
DROP INDEX IF EXISTS idx_shipment_order_consignee_customer ON shipment_order;
DROP INDEX IF EXISTS idx_shipment_order_consignee_factory ON shipment_order;
*/