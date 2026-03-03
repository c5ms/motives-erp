-- 将 bulk_order 表列 schedule_amount 重命名为 scheduled_amount
-- 若之前已执行 add_bulk_order_schedule_amount.sql 且列名为 schedule_amount，执行本脚本

ALTER TABLE bulk_order
CHANGE COLUMN schedule_amount scheduled_amount DECIMAL(19, 4) NULL COMMENT '排产预计金额';
