-- 添加最终客户字段到出运单、订舱单、出口订单

-- 出运单添加最终客户
ALTER TABLE shipment_order ADD COLUMN final_customer_id BIGINT;
COMMENT ON COLUMN shipment_order.final_customer_id IS '最终客户';

-- 订舱单添加最终客户
ALTER TABLE shipment_booking ADD COLUMN final_customer_id BIGINT;
COMMENT ON COLUMN shipment_booking.final_customer_id IS '最终客户';

-- 出口订单添加最终客户
ALTER TABLE export_order ADD COLUMN final_customer_id BIGINT;
COMMENT ON COLUMN export_order.final_customer_id IS '最终客户';