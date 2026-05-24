-- 迁移 LogisticsSettlement 到 Shipment 包
-- 1. 修改 logistics_settlement 表列名 logistics_acceptance_id → shipment_order_id
-- 2. 修改 logistics_settlement_fee 表列名 logistics_fee_id → shipment_fee_id
-- 3. 添加 shipment_fee 表字段 is_settled 和 logistics_settlement_id

-- 1. 修改 logistics_settlement 表
ALTER TABLE logistics_settlement CHANGE logistics_acceptance_id shipment_order_id BIGINT;

-- 2. 修改 logistics_settlement_fee 表
ALTER TABLE logistics_settlement_fee CHANGE logistics_fee_id shipment_fee_id BIGINT;

-- 3. 添加 shipment_fee 表字段
ALTER TABLE shipment_fee ADD COLUMN is_settled BOOLEAN DEFAULT FALSE;
ALTER TABLE shipment_fee ADD COLUMN logistics_settlement_id BIGINT;

-- 4. 添加外键约束
ALTER TABLE shipment_fee ADD CONSTRAINT fk_shipment_fee_settlement 
    FOREIGN KEY (logistics_settlement_id) REFERENCES logistics_settlement(id);