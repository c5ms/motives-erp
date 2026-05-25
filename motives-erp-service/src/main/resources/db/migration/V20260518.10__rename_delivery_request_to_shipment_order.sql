-- 重命名 delivery_request 表为 shipment_order
ALTER TABLE delivery_request RENAME TO shipment_order;

-- 重命名 bulk_shipment 表中的 delivery_request_id 列
ALTER TABLE bulk_shipment CHANGE delivery_request_id shipment_order_id BIGINT;

-- 重命名 material_shipment 表中的 delivery_request_id 列
ALTER TABLE material_shipment CHANGE delivery_request_id shipment_order_id BIGINT;

-- 重命名 material_intercompany_ledger 表中的 delivery_request_id 列
ALTER TABLE material_intercompany_ledger CHANGE delivery_request_id shipment_order_id BIGINT;

-- 重命名 material_intercompany_ledger_transaction 表中的 delivery_request_id 列
ALTER TABLE material_intercompany_ledger_transaction CHANGE delivery_request_id shipment_order_id BIGINT;

-- 重命名 material_inbound_ledger_transaction 表中的 delivery_request_id 列
ALTER TABLE material_inbound_ledger_transaction CHANGE delivery_request_id shipment_order_id BIGINT;
