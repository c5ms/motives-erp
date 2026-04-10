ALTER TABLE bulk_shipment ADD COLUMN no VARCHAR(50);
CREATE INDEX idx_bulk_shipment_no ON bulk_shipment(no);