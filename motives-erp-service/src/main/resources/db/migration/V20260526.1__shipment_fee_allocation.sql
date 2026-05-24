-- 1. ShipmentOrder 添加费用分摊方式字段
ALTER TABLE shipment_order
ADD COLUMN fee_allocation_method VARCHAR(30) DEFAULT 'VOLUME'
COMMENT '费用分摊方式：QUANTITY/GROSS_WEIGHT/NET_WEIGHT/VOLUME/VALUE';

-- 2. ShipmentFeeAllocation 添加出货单关联字段（支持新的分摊来源）
ALTER TABLE logistics_fee_allocation
ADD COLUMN shipment_order_id BIGINT COMMENT '出货单ID（新分摊来源）';

ALTER TABLE logistics_fee_allocation
ADD COLUMN shipment_fee_id BIGINT COMMENT '出货单费用ID（新分摊来源）';

-- 3. 添加索引
CREATE INDEX idx_logistics_fee_allocation_shipment_order_id
ON logistics_fee_allocation(shipment_order_id);

CREATE INDEX idx_logistics_fee_allocation_shipment_fee_id
ON logistics_fee_allocation(shipment_fee_id);
