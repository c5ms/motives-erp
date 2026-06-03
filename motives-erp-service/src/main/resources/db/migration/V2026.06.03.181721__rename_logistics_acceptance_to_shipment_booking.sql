-- 重命名 BulkShipment 的物流受理ID字段为订舱单ID
ALTER TABLE bulk_shipment CHANGE COLUMN logistics_acceptance_id shipment_booking_id BIGINT;