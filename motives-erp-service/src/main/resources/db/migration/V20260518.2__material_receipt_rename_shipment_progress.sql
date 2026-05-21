-- MaterialReceipt: 将 shipment_status 列名改为 shipment_progress
-- 保持命名一致性：所有 xxxProgress 属性使用 xxx_progress 列名

ALTER TABLE material_receipt RENAME COLUMN shipment_status TO shipment_progress;