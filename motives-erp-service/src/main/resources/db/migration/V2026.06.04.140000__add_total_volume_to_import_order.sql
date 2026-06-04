-- 添加总体积汇总字段到进口单表
ALTER TABLE import_order ADD COLUMN total_volume DECIMAL(20, 4) DEFAULT 0;