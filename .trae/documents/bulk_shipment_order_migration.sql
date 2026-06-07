-- ============================================================
-- ShipmentOrder → BulkShipmentOrder 数据库迁移脚本
-- 业务定位：成衣走货单
-- 注意：生产环境需 DBA 审核后执行
-- ============================================================

-- 1. 主表重命名
ALTER TABLE shipment_order RENAME TO bulk_shipment_order;

-- 2. 外键列重命名（export_order → bulk_shipment_order）
ALTER TABLE export_order CHANGE shipment_order_id bulk_shipment_order_id BIGINT;

-- 3. 外键列重命名（bulk_shipment → bulk_shipment_order）
ALTER TABLE bulk_shipment CHANGE shipment_order_id bulk_shipment_order_id BIGINT;

-- 4. 外键列重命名（logistics_settlement → bulk_shipment_order）
ALTER TABLE logistics_settlement CHANGE shipment_order_id bulk_shipment_order_id BIGINT;

-- 5. 外键列重命名（shipment_fee_allocation → bulk_shipment_order）
ALTER TABLE shipment_fee_allocation CHANGE shipment_order_id bulk_shipment_order_id BIGINT;

-- 6. 外键列重命名（shipment_fee 废弃字段 → bulk_shipment_order）
ALTER TABLE shipment_fee CHANGE shipment_order_id bulk_shipment_order_id BIGINT;

-- 7. 外键列重命名（bulk_cost_shipment → bulk_shipment_order）
ALTER TABLE bulk_cost_shipment CHANGE shipment_order_id bulk_shipment_order_id BIGINT;

-- 8. 外键列重命名（material_receipt → bulk_shipment_order）
ALTER TABLE material_receipt CHANGE shipment_order_id bulk_shipment_order_id BIGINT;

-- 9. 外键约束重建（如存在）
-- 先删除旧外键约束，再创建新约束
-- 注意：实际约束名需根据数据库当前约束名调整
-- ALTER TABLE export_order DROP FOREIGN KEY fk_export_order_shipment_order;
-- ALTER TABLE export_order ADD CONSTRAINT fk_export_order_bulk_shipment_order FOREIGN KEY (bulk_shipment_order_id) REFERENCES bulk_shipment_order(id);
-- 
-- ALTER TABLE bulk_shipment DROP FOREIGN KEY fk_bulk_shipment_shipment_order;
-- ALTER TABLE bulk_shipment ADD CONSTRAINT fk_bulk_shipment_bulk_shipment_order FOREIGN KEY (bulk_shipment_order_id) REFERENCES bulk_shipment_order(id);
-- 
-- ALTER TABLE logistics_settlement DROP FOREIGN KEY fk_logistics_settlement_shipment_order;
-- ALTER TABLE logistics_settlement ADD CONSTRAINT fk_logistics_settlement_bulk_shipment_order FOREIGN KEY (bulk_shipment_order_id) REFERENCES bulk_shipment_order(id);
--
-- ALTER TABLE shipment_fee_allocation DROP FOREIGN KEY fk_shipment_fee_allocation_shipment_order;
-- ALTER TABLE shipment_fee_allocation ADD CONSTRAINT fk_shipment_fee_allocation_bulk_shipment_order FOREIGN KEY (bulk_shipment_order_id) REFERENCES bulk_shipment_order(id);
