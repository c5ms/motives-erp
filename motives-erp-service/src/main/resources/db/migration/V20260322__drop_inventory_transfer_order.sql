-- 彻底删除旧版库存调拨单（InventoryTransferOrder）相关表与列

-- 删除库存调拨单明细表、主表（有外键时先删子表）
DROP TABLE IF EXISTS inventory_transfer_order_item;
DROP TABLE IF EXISTS inventory_transfer_order;

-- material_transfer 去掉旧版调拨单关联
ALTER TABLE material_transfer DROP COLUMN inventory_transfer_order_id;

-- inventory_log 去掉旧版调拨单关联
ALTER TABLE inventory_log DROP COLUMN inventory_transfer_order_id;
ALTER TABLE inventory_log DROP COLUMN inventory_transfer_order_item_id;

-- stock_transaction 去掉旧版调拨单关联
ALTER TABLE stock_transaction DROP COLUMN transfer_order_id;
ALTER TABLE stock_transaction DROP COLUMN transfer_order_item_id;
