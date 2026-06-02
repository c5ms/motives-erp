-- 添加提单号和离装运港时间字段到订舱单

ALTER TABLE shipment_booking ADD COLUMN bill_of_lading_no VARCHAR(50);
ALTER TABLE shipment_booking ADD COLUMN departure_date DATE;

-- 添加注释
COMMENT ON COLUMN shipment_booking.bill_of_lading_no IS '提单号';
COMMENT ON COLUMN shipment_booking.departure_date IS '离装运港时间';