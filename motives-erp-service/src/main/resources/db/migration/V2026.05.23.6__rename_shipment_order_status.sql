UPDATE shipment_order SET status = 'BOOKED' WHERE status = 'EFFECTIVE';
UPDATE shipment_order SET status = 'SHIPPED' WHERE status = 'COMPLETED';