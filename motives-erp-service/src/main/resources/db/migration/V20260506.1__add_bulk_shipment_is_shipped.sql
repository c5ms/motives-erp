-- 新增已走货标识字段（订舱完成时标记）
ALTER TABLE bulk_shipment ADD COLUMN is_shipped BOOLEAN DEFAULT FALSE;