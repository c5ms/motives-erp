-- 重命名 shipment_order 表为 export_order
ALTER TABLE shipment_order RENAME TO export_order;

-- 重命名 bulk_shipment 表中的 shipment_order_id 列
ALTER TABLE bulk_shipment CHANGE shipment_order_id export_order_id BIGINT;

-- 重命名 material_shipment 表中的 shipment_order_id 列
ALTER TABLE material_shipment CHANGE shipment_order_id export_order_id BIGINT;

-- 重命名 material_intercompany_ledger 表中的 shipment_order_id 列
ALTER TABLE material_intercompany_ledger CHANGE shipment_order_id export_order_id BIGINT;

-- 重命名 material_intercompany_ledger_transaction 表中的 shipment_order_id 列
ALTER TABLE material_intercompany_ledger_transaction CHANGE shipment_order_id export_order_id BIGINT;

-- 重命名 material_inbound_ledger_transaction 表中的 shipment_order_id 列
ALTER TABLE material_inbound_ledger_transaction CHANGE shipment_order_id export_order_id BIGINT;
