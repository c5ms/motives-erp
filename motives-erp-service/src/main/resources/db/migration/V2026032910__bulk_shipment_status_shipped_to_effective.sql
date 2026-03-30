-- 走货单状态二态化：SHIPPED 合并为 EFFECTIVE（已走货）
UPDATE bulk_shipment
SET status = 'EFFECTIVE'
WHERE status = 'SHIPPED';
