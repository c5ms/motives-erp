-- =====================================================
-- 数据库迁移脚本：DeliveryBooking → LogisticsAcceptance
-- 生成时间：2026-05-18
-- 说明：重命名表名和列名以匹配新的实体命名
-- =====================================================

-- 注意：执行前请备份数据库！

-- =====================================================
-- 第一步：删除外键约束
-- =====================================================

-- 删除 delivery_booking_fee 的外键约束
ALTER TABLE delivery_booking_fee DROP FOREIGN KEY IF EXISTS fk_delivery_booking_fee_delivery_booking;
ALTER TABLE delivery_booking_fee DROP FOREIGN KEY IF EXISTS fk_delivery_booking_fee_delivery_booking_settlement;

-- 删除 delivery_booking_fee_allocation 的外键约束
ALTER TABLE delivery_booking_fee_allocation DROP FOREIGN KEY IF EXISTS fk_fee_allocation_delivery_booking;
ALTER TABLE delivery_booking_fee_allocation DROP FOREIGN KEY IF EXISTS fk_fee_allocation_delivery_booking_fee;

-- 删除 delivery_booking_settlement 的外键约束
ALTER TABLE delivery_booking_settlement DROP FOREIGN KEY IF EXISTS fk_settlement_delivery_booking;

-- 删除 delivery_booking_settlement_fee 的外键约束
ALTER TABLE delivery_booking_settlement_fee DROP FOREIGN KEY IF EXISTS fk_settlement_fee_delivery_booking_settlement;
ALTER TABLE delivery_booking_settlement_fee DROP FOREIGN KEY IF EXISTS fk_settlement_fee_delivery_booking_fee;

-- =====================================================
-- 第二步：重命名表
-- =====================================================

-- 重命名主表
ALTER TABLE delivery_booking RENAME TO logistics_acceptance;

-- 重命名费用表
ALTER TABLE delivery_booking_fee RENAME TO logistics_fee;

-- 重命名费用分摊表
ALTER TABLE delivery_booking_fee_allocation RENAME TO logistics_fee_allocation;

-- 重命名结算表
ALTER TABLE delivery_booking_settlement RENAME TO logistics_settlement;

-- 重命名结算费用表
ALTER TABLE delivery_booking_settlement_fee RENAME TO logistics_settlement_fee;

-- =====================================================
-- 第三步：重命名列
-- =====================================================

-- logistics_fee 表列重命名
ALTER TABLE logistics_fee CHANGE delivery_booking_id logistics_acceptance_id BIGINT;
ALTER TABLE logistics_fee CHANGE delivery_booking_settlement_id logistics_settlement_id BIGINT;

-- logistics_fee_allocation 表列重命名
ALTER TABLE logistics_fee_allocation CHANGE delivery_booking_id logistics_acceptance_id BIGINT;
ALTER TABLE logistics_fee_allocation CHANGE delivery_booking_fee_id logistics_fee_id BIGINT;

-- logistics_settlement 表列重命名
ALTER TABLE logistics_settlement CHANGE delivery_booking_id logistics_acceptance_id BIGINT;

-- logistics_settlement_fee 表列重命名
ALTER TABLE logistics_settlement_fee CHANGE delivery_booking_settlement_id logistics_settlement_id BIGINT;
ALTER TABLE logistics_settlement_fee CHANGE delivery_booking_fee_id logistics_fee_id BIGINT;

-- 其他关联表列重命名
-- shipment_order 表
ALTER TABLE shipment_order CHANGE delivery_booking_id logistics_acceptance_id BIGINT;

-- material_inbound_ledger_transaction 表
ALTER TABLE material_inbound_ledger_transaction CHANGE delivery_booking_id logistics_acceptance_id BIGINT;

-- bulk_shipment 表
ALTER TABLE bulk_shipment CHANGE delivery_booking_id logistics_acceptance_id BIGINT;

-- bulk_shipment_cost 表
ALTER TABLE bulk_shipment_cost CHANGE delivery_booking_fee_id logistics_fee_id BIGINT;

-- bulk_freight_cost 表
ALTER TABLE bulk_freight_cost CHANGE delivery_booking_fee_id logistics_fee_id BIGINT;

-- bulk_shipment_cost 表（新增）
ALTER TABLE bulk_shipment_cost CHANGE booking_id acceptance_id BIGINT;
ALTER TABLE bulk_shipment_cost CHANGE booking_no acceptance_no VARCHAR(50);

-- shipment_profit_ledger 表（新增）
ALTER TABLE shipment_profit_ledger CHANGE source_booking_id source_acceptance_id BIGINT;

-- =====================================================
-- 第四步：重建外键约束
-- =====================================================

-- logistics_fee 外键约束
ALTER TABLE logistics_fee
    ADD CONSTRAINT fk_logistics_fee_logistics_acceptance
    FOREIGN KEY (logistics_acceptance_id) REFERENCES logistics_acceptance(id);

ALTER TABLE logistics_fee
    ADD CONSTRAINT fk_logistics_fee_logistics_settlement
    FOREIGN KEY (logistics_settlement_id) REFERENCES logistics_settlement(id);

-- logistics_fee_allocation 外键约束
ALTER TABLE logistics_fee_allocation
    ADD CONSTRAINT fk_fee_allocation_logistics_acceptance
    FOREIGN KEY (logistics_acceptance_id) REFERENCES logistics_acceptance(id);

ALTER TABLE logistics_fee_allocation
    ADD CONSTRAINT fk_fee_allocation_logistics_fee
    FOREIGN KEY (logistics_fee_id) REFERENCES logistics_fee(id);

-- logistics_settlement 外键约束
ALTER TABLE logistics_settlement
    ADD CONSTRAINT fk_logistics_settlement_logistics_acceptance
    FOREIGN KEY (logistics_acceptance_id) REFERENCES logistics_acceptance(id);

-- logistics_settlement_fee 外键约束
ALTER TABLE logistics_settlement_fee
    ADD CONSTRAINT fk_settlement_fee_logistics_settlement
    FOREIGN KEY (logistics_settlement_id) REFERENCES logistics_settlement(id);

ALTER TABLE logistics_settlement_fee
    ADD CONSTRAINT fk_settlement_fee_logistics_fee
    FOREIGN KEY (logistics_fee_id) REFERENCES logistics_fee(id);

-- =====================================================
-- 第五步：重建索引（可选）
-- =====================================================

-- 如果存在基于旧列名的索引，需要删除并重建
-- 注意：请根据实际情况调整索引名称

-- 示例：
-- DROP INDEX idx_delivery_booking_id ON logistics_fee;
-- CREATE INDEX idx_logistics_acceptance_id ON logistics_fee(logistics_acceptance_id);

-- =====================================================
-- 验证脚本
-- =====================================================

-- 验证表是否存在
SELECT TABLE_NAME FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = DATABASE() 
AND TABLE_NAME IN ('logistics_acceptance', 'logistics_fee', 'logistics_fee_allocation', 'logistics_settlement', 'logistics_settlement_fee');

-- 验证列是否存在
SELECT TABLE_NAME, COLUMN_NAME FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() 
AND TABLE_NAME IN ('logistics_acceptance', 'logistics_fee', 'logistics_fee_allocation', 'logistics_settlement', 'logistics_settlement_fee')
AND COLUMN_NAME LIKE 'logistics_%';

-- =====================================================
-- 回滚脚本（如需回滚）
-- =====================================================

/*
-- 删除外键约束
ALTER TABLE logistics_fee DROP FOREIGN KEY IF EXISTS fk_logistics_fee_logistics_acceptance;
ALTER TABLE logistics_fee DROP FOREIGN KEY IF EXISTS fk_logistics_fee_logistics_settlement;
ALTER TABLE logistics_fee_allocation DROP FOREIGN KEY IF EXISTS fk_fee_allocation_logistics_acceptance;
ALTER TABLE logistics_fee_allocation DROP FOREIGN KEY IF EXISTS fk_fee_allocation_logistics_fee;
ALTER TABLE logistics_settlement DROP FOREIGN KEY IF EXISTS fk_logistics_settlement_logistics_acceptance;
ALTER TABLE logistics_settlement_fee DROP FOREIGN KEY IF EXISTS fk_settlement_fee_logistics_settlement;
ALTER TABLE logistics_settlement_fee DROP FOREIGN KEY IF EXISTS fk_settlement_fee_logistics_fee;

-- 重命名表
ALTER TABLE logistics_acceptance RENAME TO delivery_booking;
ALTER TABLE logistics_fee RENAME TO delivery_booking_fee;
ALTER TABLE logistics_fee_allocation RENAME TO delivery_booking_fee_allocation;
ALTER TABLE logistics_settlement RENAME TO delivery_booking_settlement;
ALTER TABLE logistics_settlement_fee RENAME TO delivery_booking_settlement_fee;

-- 重命名列
ALTER TABLE delivery_booking_fee CHANGE logistics_acceptance_id delivery_booking_id BIGINT;
ALTER TABLE delivery_booking_fee CHANGE logistics_settlement_id delivery_booking_settlement_id BIGINT;
ALTER TABLE delivery_booking_fee_allocation CHANGE logistics_acceptance_id delivery_booking_id BIGINT;
ALTER TABLE delivery_booking_fee_allocation CHANGE logistics_fee_id delivery_booking_fee_id BIGINT;
ALTER TABLE delivery_booking_settlement CHANGE logistics_acceptance_id delivery_booking_id BIGINT;
ALTER TABLE delivery_booking_settlement_fee CHANGE logistics_settlement_id delivery_booking_settlement_id BIGINT;
ALTER TABLE delivery_booking_settlement_fee CHANGE logistics_fee_id delivery_booking_fee_id BIGINT;

-- 重建外键约束（恢复原有约束名）
-- ... 根据原有约束名重建
*/
