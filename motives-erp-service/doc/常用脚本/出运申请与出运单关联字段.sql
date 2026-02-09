-- 出运申请与出运单关联、大货出运与出运单号传递：新增字段
-- delivery_request.delivery_order_id：出运单ID（受理后）
-- bulk_shipment.delivery_order_id：出运单ID（受理后由物流协调写入）
-- delivery_order_item.delivery_request_id：出运申请ID（来自出运申请时）

ALTER TABLE delivery_request ADD COLUMN delivery_order_id BIGINT NULL;
ALTER TABLE bulk_shipment ADD COLUMN delivery_order_id BIGINT NULL;
ALTER TABLE delivery_order_item ADD COLUMN delivery_request_id BIGINT NULL;
