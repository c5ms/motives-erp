-- 添加 shipment_order_id 列到 export_order 表
ALTER TABLE export_order ADD COLUMN shipment_order_id BIGINT NULL;

-- 添加外键约束
ALTER TABLE export_order 
ADD CONSTRAINT fk_export_order_shipment_order 
FOREIGN KEY (shipment_order_id) REFERENCES shipment_order(id);

-- 添加索引
CREATE INDEX idx_export_order_shipment_order_id ON export_order(shipment_order_id);
