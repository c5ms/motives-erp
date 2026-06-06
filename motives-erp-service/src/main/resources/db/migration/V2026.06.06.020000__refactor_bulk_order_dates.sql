-- 大货订单交期字段重构
-- 业务背景：简化交期字段命名，删除冗余字段

-- 1. 重命名交期字段（简化命名）
ALTER TABLE bulk_order
    CHANGE COLUMN customer_requested_factory_date required_factory_date DATE COMMENT '要求出厂日';

ALTER TABLE bulk_order
    CHANGE COLUMN customer_requested_departure_date required_departure_date DATE COMMENT '要求离港日';

ALTER TABLE bulk_order
    CHANGE COLUMN customer_requested_arrival_date required_arrival_date DATE COMMENT '要求到港日';

-- 2. 删除冗余字段
ALTER TABLE bulk_order DROP COLUMN delivery_date;
ALTER TABLE bulk_order DROP COLUMN technic_id;

-- 3. 添加必填约束（required_factory_date）
-- 注意：先检查是否有空值，如果有需要先填充历史数据
-- ALTER TABLE bulk_order MODIFY COLUMN required_factory_date DATE NOT NULL COMMENT '要求出厂日（必填）';