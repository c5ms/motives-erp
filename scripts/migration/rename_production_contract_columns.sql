-- 重命名加工合同工厂相关列
-- 执行时间：2026-03-10
-- 说明：将 factory_id 重命名为 production_factory_id，将 receiving_factory_id 重命名为 payment_factory_id

ALTER TABLE production_contract 
    CHANGE COLUMN factory_id production_factory_id BIGINT COMMENT '生产工厂 ID',
    CHANGE COLUMN receiving_factory_id payment_factory_id BIGINT COMMENT '收款工厂 ID';
