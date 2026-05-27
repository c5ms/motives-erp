-- 添加出货单订舱进展字段
ALTER TABLE shipment_order ADD COLUMN booking_progress VARCHAR(20) DEFAULT 'NONE';

-- 更新现有数据
UPDATE shipment_order 
SET booking_progress = 
  CASE 
    WHEN booking_id IS NULL THEN 'NONE'
    ELSE 'PENDING'
  END;

-- 添加注释
COMMENT ON COLUMN shipment_order.booking_progress IS '订舱进展：NONE-未订舱，PENDING-待订舱，BOOKING-订舱中，BOOKED-已订舱';
