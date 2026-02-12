-- 1. ProductionSchedule 列重命名：material_remainder_status -> stock_status
ALTER TABLE production_schedule RENAME COLUMN material_remainder_status TO stock_status;

-- 2. 将 contract_status 和 stock_status 从旧枚举迁移到 IsCompleted
-- 映射：PENDING->PENDING, DRAFT->ONGOING, EFFECTIVE->COMPLETED

UPDATE production_schedule SET contract_status = 'ONGOING' WHERE contract_status = 'DRAFT';
UPDATE production_schedule SET contract_status = 'COMPLETED' WHERE contract_status = 'EFFECTIVE';

UPDATE production_schedule SET stock_status = 'ONGOING' WHERE stock_status = 'DRAFT';
UPDATE production_schedule SET stock_status = 'COMPLETED' WHERE stock_status = 'EFFECTIVE';
