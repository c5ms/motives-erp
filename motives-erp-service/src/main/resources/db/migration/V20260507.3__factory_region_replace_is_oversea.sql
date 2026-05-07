-- 1. 添加新字段
ALTER TABLE sys_factory ADD COLUMN region VARCHAR(20) DEFAULT 'DOMESTIC';

-- 2. 数据迁移（is_oversea → region）
UPDATE sys_factory
SET region = CASE 
    WHEN is_oversea = true THEN 'OVERSEAS' 
    ELSE 'DOMESTIC' 
END;

-- 3. 删除旧字段（破坏性改动）
ALTER TABLE sys_factory DROP COLUMN is_oversea;