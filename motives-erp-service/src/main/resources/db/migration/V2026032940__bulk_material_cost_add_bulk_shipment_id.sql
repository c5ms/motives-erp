ALTER TABLE bulk_material_cost ADD COLUMN bulk_shipment_id BIGINT COMMENT '出货单ID';

ALTER TABLE bulk_material_cost ADD INDEX idx_bulk_shipment (bulk_shipment_id);

UPDATE bulk_material_cost mc
JOIN bulk_shipment_cost bsc ON mc.shipment_cost_id = bsc.id
SET mc.bulk_shipment_id = bsc.bulk_shipment_id
WHERE mc.bulk_shipment_id IS NULL;