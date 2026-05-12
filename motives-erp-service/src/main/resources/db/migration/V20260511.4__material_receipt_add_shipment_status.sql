-- 添加 shipment_status 字段到 material_receipt 表
ALTER TABLE material_receipt ADD COLUMN IF NOT EXISTS shipment_status VARCHAR(20) DEFAULT 'NA';

-- 更新现有数据：供应商出运的收料单，设置为 NA
UPDATE material_receipt mr
SET mr.shipment_status = 'NA'
WHERE mr.is_own_transport = FALSE OR mr.is_own_transport IS NULL;

-- 我司出运的收料单，如果所有批次都是 COMPLETED，则设置为 COMPLETED
UPDATE material_receipt mr
SET mr.shipment_status = 'COMPLETED'
WHERE mr.is_own_transport = TRUE
AND NOT EXISTS (
    SELECT 1 FROM material_batch mb 
    WHERE mb.material_receipt_id = mr.id 
    AND mb.shipment_status != 'COMPLETED'
);

-- 我司出运的收料单，如果有批次是 ONGOING，则设置为 ONGOING
UPDATE material_receipt mr
SET mr.shipment_status = 'ONGOING'
WHERE mr.is_own_transport = TRUE
AND EXISTS (
    SELECT 1 FROM material_batch mb 
    WHERE mb.material_receipt_id = mr.id 
    AND mb.shipment_status = 'ONGOING'
);

-- 其他我司出运的收料单，设置为 PENDING
UPDATE material_receipt mr
SET mr.shipment_status = 'PENDING'
WHERE mr.is_own_transport = TRUE
AND mr.shipment_status = 'NA';