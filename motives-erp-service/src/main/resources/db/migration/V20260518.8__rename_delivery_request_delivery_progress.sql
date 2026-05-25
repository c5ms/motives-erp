-- DeliveryRequest 表：delivery_progress 重命名为 shipment_progress
ALTER TABLE delivery_request CHANGE COLUMN delivery_progress shipment_progress VARCHAR(20);