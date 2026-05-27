-- 添加出货单出口进展字段
ALTER TABLE shipment_order ADD COLUMN export_progress VARCHAR(20) DEFAULT 'NONE';

-- 更新现有数据
UPDATE shipment_order 
SET export_progress = 
  CASE 
    WHEN id IN (SELECT shipment_order_id FROM export_order) THEN 'PENDING'
    ELSE 'NONE'
  END;

-- 添加注释
COMMENT ON COLUMN shipment_order.export_progress IS '出口进展：NONE-未出口，PENDING-待出口，ONGOING-出口中，COMPLETED-已出口';
