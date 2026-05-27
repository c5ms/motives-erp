-- 重构业务模式枚举值

-- 1. 更新 export_order 表
UPDATE export_order SET business_mode = 'MATERIAL_EXPORT_FOR_PRODUCTION' WHERE business_mode = 'DOMESTIC_PURCHASE_EXPORT';
UPDATE export_order SET business_mode = 'DOMESTIC_BULK_EXPORT' WHERE business_mode = 'DOMESTIC_SHIPMENT';
UPDATE export_order SET business_mode = 'OVERSEAS_BULK_DELIVERY' WHERE business_mode = 'OVERSEAS_SHIPMENT';
-- OTHER 需要根据具体场景判断，暂时设置为 NULL（需要人工处理或后续脚本处理）
UPDATE export_order SET business_mode = NULL WHERE business_mode = 'OTHER';

-- 2. 更新 shipment_order 表
UPDATE shipment_order SET business_mode = 'MATERIAL_EXPORT_FOR_PRODUCTION' WHERE business_mode = 'DOMESTIC_PURCHASE_EXPORT';
UPDATE shipment_order SET business_mode = 'DOMESTIC_BULK_EXPORT' WHERE business_mode = 'DOMESTIC_SHIPMENT';
UPDATE shipment_order SET business_mode = 'OVERSEAS_BULK_DELIVERY' WHERE business_mode = 'OVERSEAS_SHIPMENT';
UPDATE shipment_order SET business_mode = NULL WHERE business_mode = 'OTHER';

-- 3. 更新 shipment_profit_ledger 表
UPDATE shipment_profit_ledger SET shipment_type = 'MATERIAL_EXPORT_FOR_PRODUCTION' WHERE shipment_type = 'DOMESTIC_PURCHASE_EXPORT';
UPDATE shipment_profit_ledger SET shipment_type = 'DOMESTIC_BULK_EXPORT' WHERE shipment_type = 'DOMESTIC_SHIPMENT';
UPDATE shipment_profit_ledger SET shipment_type = 'OVERSEAS_BULK_DELIVERY' WHERE shipment_type = 'OVERSEAS_SHIPMENT';
UPDATE shipment_profit_ledger SET shipment_type = NULL WHERE shipment_type = 'OTHER';