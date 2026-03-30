ALTER TABLE bulk_shipment ADD COLUMN material_cost DECIMAL(18, 8) DEFAULT 0 COMMENT '物料成本';
ALTER TABLE bulk_shipment ADD COLUMN processing_cost DECIMAL(18, 8) DEFAULT 0 COMMENT '加工成本';
ALTER TABLE bulk_shipment ADD COLUMN shipping_cost DECIMAL(18, 8) DEFAULT 0 COMMENT '运输成本';
ALTER TABLE bulk_shipment ADD COLUMN total_cost DECIMAL(18, 8) DEFAULT 0 COMMENT '总成本';
ALTER TABLE bulk_shipment ADD COLUMN currency VARCHAR(20) COMMENT '货币';