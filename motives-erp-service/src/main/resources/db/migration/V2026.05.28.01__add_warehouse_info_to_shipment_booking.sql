-- 添加进仓信息字段到订舱单
ALTER TABLE shipment_booking ADD COLUMN warehouse_no VARCHAR(100);
ALTER TABLE shipment_booking ADD COLUMN warehouse_address VARCHAR(500);

-- 添加注释
COMMENT ON COLUMN shipment_booking.warehouse_no IS '进仓编号';
COMMENT ON COLUMN shipment_booking.warehouse_address IS '进仓地址';