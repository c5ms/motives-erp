-- 大货订单与排产一对一关系：新增字段并迁移数据

-- 1. 新增 bulk_order.production_schedule_id 字段
ALTER TABLE bulk_order ADD COLUMN production_schedule_id BIGINT;

-- 2. 迁移现有数据：从 production_schedule.bulk_order_id 反向填充
-- 对于每个大货订单，取第一个排产的 ID（按创建时间排序）
UPDATE bulk_order bo
SET production_schedule_id = (
    SELECT ps.id 
    FROM production_schedule ps 
    WHERE ps.bulk_order_id = bo.id 
    ORDER BY ps.created_at ASC 
    LIMIT 1
)
WHERE EXISTS (
    SELECT 1 FROM production_schedule ps WHERE ps.bulk_order_id = bo.id
);

-- 3. 添加唯一约束
ALTER TABLE bulk_order ADD CONSTRAINT uk_bulk_order_production_schedule UNIQUE (production_schedule_id);

-- 4. 添加外键约束（可选，根据实际需求）
-- ALTER TABLE bulk_order ADD CONSTRAINT fk_bulk_order_production_schedule 
--     FOREIGN KEY (production_schedule_id) REFERENCES production_schedule(id);
