-- 1. ShipmentOrder 表新增字段
ALTER TABLE shipment_order 
ADD COLUMN shipment_progress VARCHAR(20) DEFAULT 'PENDING' COMMENT '物流订舱进度';

ALTER TABLE shipment_order 
ADD COLUMN container_type VARCHAR(50) COMMENT '箱型';

ALTER TABLE shipment_order 
ADD COLUMN container_quantity INT COMMENT '箱量';

ALTER TABLE shipment_order 
ADD COLUMN transport_type VARCHAR(20) COMMENT '运输方式';

ALTER TABLE shipment_order 
ADD COLUMN packing_description VARCHAR(500) COMMENT '包装描述';

-- 2. ExportOrder 表删除字段
ALTER TABLE export_order 
DROP COLUMN logistics_acceptance_id;

ALTER TABLE export_order 
DROP COLUMN shipment_progress;

-- 3. 数据迁移：将 ExportOrder 的物流状态迁移到 ShipmentOrder
UPDATE shipment_order so
SET so.shipment_progress = (
    SELECT eo.shipment_progress 
    FROM export_order eo 
    WHERE eo.shipment_order_id = so.id 
    LIMIT 1
)
WHERE EXISTS (
    SELECT 1 FROM export_order eo WHERE eo.shipment_order_id = so.id
);

-- 4. 设置默认值
UPDATE shipment_order 
SET shipment_progress = 'PENDING' 
WHERE shipment_progress IS NULL;
