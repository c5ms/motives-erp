-- MaterialShipment → MaterialExport 重命名迁移

-- 表重命名
ALTER TABLE material_shipment RENAME TO material_export;

-- 外键列重命名
ALTER TABLE material_batch CHANGE material_shipment_id material_export_id BIGINT;
ALTER TABLE logistics_fee_allocation CHANGE material_shipment_id material_export_id BIGINT;
ALTER TABLE shipment_profit_ledger CHANGE material_shipment_id material_export_id BIGINT;
ALTER TABLE bulk_cost_freight CHANGE material_shipment_id material_export_id BIGINT;
ALTER TABLE material_inbound_ledger_transaction CHANGE material_shipment_id material_export_id BIGINT;
ALTER TABLE material_intercompany_ledger_transaction CHANGE material_shipment_id material_export_id BIGINT;
ALTER TABLE material_intercompany_ledger CHANGE material_shipment_id material_export_id BIGINT;
