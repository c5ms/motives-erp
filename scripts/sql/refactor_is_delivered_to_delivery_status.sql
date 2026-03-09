-- 重构 is_delivered 字段为 delivery_status 枚举类型
-- 参考 stock_status 逻辑：PENDING=待走货，ONGOING=走货中，COMPLETED=走货完成

-- 1. 添加新字段 delivery_status
ALTER TABLE production_schedule 
ADD COLUMN delivery_status VARCHAR(20) DEFAULT 'PENDING';

-- 2. 迁移现有数据
-- 已完成的设为 COMPLETED，其余根据 delivered_qty 判断
UPDATE production_schedule 
SET delivery_status = CASE 
    WHEN is_delivered = TRUE THEN 'COMPLETED'
    WHEN delivered_qty > 0 THEN 'ONGOING'
    ELSE 'PENDING'
END;

-- 3. 删除旧字段 is_delivered
ALTER TABLE production_schedule 
DROP COLUMN is_delivered;

-- 4. 添加注释
COMMENT ON COLUMN production_schedule.delivery_status IS '走货状态：PENDING=待走货，ONGOING=走货中，COMPLETED=走货完成';
