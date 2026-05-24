-- 重命名 ShipmentOrder.sellers 字段为 seller
ALTER TABLE shipment_order CHANGE sellers_id seller_id BIGINT;