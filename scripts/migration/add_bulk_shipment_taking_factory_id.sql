-- 走货计划增加结单工厂字段（从大货订单读取并持久化）
-- 执行前请确认已备份

ALTER TABLE bulk_shipment
ADD COLUMN IF NOT EXISTS taking_factory_id BIGINT NULL COMMENT '结单工厂ID';

-- 历史数据回填：从关联的大货订单取结单工厂
UPDATE bulk_shipment bs
SET taking_factory_id = (SELECT bo.factory_id FROM bulk_order bo WHERE bo.id = bs.bulk_order_id)
WHERE bs.bulk_order_id IS NOT NULL AND bs.taking_factory_id IS NULL;
