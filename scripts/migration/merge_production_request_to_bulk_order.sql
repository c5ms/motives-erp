-- =============================================
-- ProductionRequest 合并迁移脚本
-- 功能：将 ProductionRequest 字段合并到 BulkOrder
-- 日期：2026-03-03
-- =============================================

-- 1. 数据备份
CREATE TABLE IF NOT EXISTS production_request_backup AS 
SELECT * FROM production_request;

CREATE TABLE IF NOT EXISTS production_schedule_backup AS 
SELECT * FROM production_schedule;

CREATE TABLE IF NOT EXISTS production_report_backup AS 
SELECT * FROM production_report;

-- 2. 在 bulk_order 表增加进度字段
ALTER TABLE bulk_order 
ADD COLUMN IF NOT EXISTS scheduled_qty INT DEFAULT 0,
ADD COLUMN IF NOT EXISTS produced_qty INT DEFAULT 0,
ADD COLUMN IF NOT EXISTS production_completed BIT DEFAULT 0;

-- 3. 修改 production_schedule 表，将 request_id 外键改为 bulk_order_id
-- 3.1 先添加新的 bulk_order_id 字段
ALTER TABLE production_schedule 
ADD COLUMN IF NOT EXISTS bulk_order_id_new BIGINT;

-- 3.2 从 production_request 表迁移数据
UPDATE production_schedule ps
SET bulk_order_id_new = (
    SELECT pr.bulk_order_id 
    FROM production_request pr 
    WHERE pr.id = ps.request_id
);

-- 3.3 删除旧的 request_id 外键约束（如果存在）
ALTER TABLE production_schedule 
DROP FOREIGN KEY IF EXISTS FKp7kx3vw9j8y3q8z5x6w2v1u0t;

-- 3.4 删除 request_id 字段
ALTER TABLE production_schedule 
DROP COLUMN IF EXISTS request_id;

-- 3.5 重命名 bulk_order_id_new 为 bulk_order_id
ALTER TABLE production_schedule 
CHANGE COLUMN bulk_order_id_new bulk_order_id BIGINT;

-- 3.6 添加外键约束
ALTER TABLE production_schedule 
ADD CONSTRAINT fk_schedule_bulk_order 
FOREIGN KEY (bulk_order_id) REFERENCES bulk_order(id);

-- 4. 修改 production_report 表，将 plan_id 外键改为 bulk_order_id
-- 4.1 先添加新的 bulk_order_id 字段
ALTER TABLE production_report 
ADD COLUMN IF NOT EXISTS bulk_order_id_new BIGINT;

-- 4.2 从 production_request 表迁移数据
UPDATE production_report pr
SET bulk_order_id_new = (
    SELECT prq.bulk_order_id 
    FROM production_request prq 
    WHERE prq.id = pr.plan_id
);

-- 4.3 删除旧的 plan_id 外键约束（如果存在）
ALTER TABLE production_report 
DROP FOREIGN KEY IF EXISTS FKq8l9x2w3v4u5t6s7r8y9z0a1b;

-- 4.4 删除 plan_id 字段
ALTER TABLE production_report 
DROP COLUMN IF EXISTS plan_id;

-- 4.5 重命名 bulk_order_id_new 为 bulk_order_id
ALTER TABLE production_report 
CHANGE COLUMN bulk_order_id_new bulk_order_id BIGINT;

-- 4.6 添加外键约束
ALTER TABLE production_report 
ADD CONSTRAINT fk_report_bulk_order 
FOREIGN KEY (bulk_order_id) REFERENCES bulk_order(id);

-- 5. 迁移进度数据到 bulk_order
UPDATE bulk_order bo
SET scheduled_qty = (
    SELECT COALESCE(pr.scheduled_qty, 0)
    FROM production_request pr
    WHERE pr.bulk_order_id = bo.id
),
produced_qty = (
    SELECT COALESCE(pr.produced_qty, 0)
    FROM production_request pr
    WHERE pr.bulk_order_id = bo.id
),
production_completed = (
    SELECT COALESCE(pr.production_completed, 0)
    FROM production_request pr
    WHERE pr.bulk_order_id = bo.id
)
WHERE EXISTS (
    SELECT 1 FROM production_request pr WHERE pr.bulk_order_id = bo.id
);

-- 6. 可选：删除 production_request 表（先注释掉，确认无误后再执行）
-- DROP TABLE IF EXISTS production_request;

-- =============================================
-- 回滚脚本（仅在需要时执行）
-- =============================================

-- 恢复 production_request 表
-- CREATE TABLE production_request AS SELECT * FROM production_request_backup;

-- 恢复 production_schedule 表
-- ALTER TABLE production_schedule ADD COLUMN request_id BIGINT;
-- UPDATE production_schedule ps
-- SET request_id = (
--     SELECT pr.id FROM production_request_backup pr 
--     WHERE pr.bulk_order_id = ps.bulk_order_id
-- );
-- ALTER TABLE production_schedule DROP FOREIGN KEY fk_schedule_bulk_order;
-- ALTER TABLE production_schedule DROP COLUMN bulk_order_id;
-- ALTER TABLE production_schedule ADD CONSTRAINT fk_schedule_request 
-- FOREIGN KEY (request_id) REFERENCES production_request(id);

-- 恢复 production_report 表
-- ALTER TABLE production_report ADD COLUMN plan_id BIGINT;
-- UPDATE production_report pr
-- SET plan_id = (
--     SELECT prq.id FROM production_request_backup prq 
--     WHERE prq.bulk_order_id = pr.bulk_order_id
-- );
-- ALTER TABLE production_report DROP FOREIGN KEY fk_report_bulk_order;
-- ALTER TABLE production_report DROP COLUMN bulk_order_id;
-- ALTER TABLE production_report ADD CONSTRAINT fk_report_plan 
-- FOREIGN KEY (plan_id) REFERENCES production_request(id);

-- 删除 bulk_order 新增字段
-- ALTER TABLE bulk_order 
-- DROP COLUMN scheduled_qty,
-- DROP COLUMN produced_qty,
-- DROP COLUMN production_completed;
