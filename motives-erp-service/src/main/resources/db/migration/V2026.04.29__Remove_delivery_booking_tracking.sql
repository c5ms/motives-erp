-- 1. 更新状态数据：将跟踪状态改为 EFFECTIVE/ONGOING
UPDATE delivery_booking SET status = 'EFFECTIVE' WHERE status IN ('BOOKED', 'CARGO_READY', 'SHIPPED', 'DELIVERED');
UPDATE delivery_request SET status = 'ONGOING' WHERE status IN ('BOOKED', 'CARGO_READY', 'SHIPPED', 'DELIVERED');

-- 2. 删除跟踪字段
ALTER TABLE delivery_booking 
  DROP COLUMN booked_at,
  DROP COLUMN booking_no,
  DROP COLUMN booking_remark,
  DROP COLUMN cargo_ready_at,
  DROP COLUMN cargo_ready_remark,
  DROP COLUMN shipped_at,
  DROP COLUMN shipped_remark,
  DROP COLUMN delivered_at,
  DROP COLUMN delivered_remark;