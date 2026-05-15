-- 恢复 shipment_status 字段
ALTER TABLE material_batch ADD COLUMN IF NOT EXISTS shipment_status VARCHAR(20) DEFAULT 'NA';

-- 更新现有数据：供应商出运的收料单，批次设置为 NA
UPDATE material_batch mb
JOIN material_receipt mr ON mb.material_receipt_id = mr.id
SET mb.shipment_status = 'NA'
WHERE mr.is_own_transport = FALSE OR mr.is_own_transport IS NULL;

-- 我司出运的收料单，已关联出运的设置为 COMPLETED
UPDATE material_batch mb
SET mb.shipment_status = 'COMPLETED'
WHERE mb.material_shipment_id IS NOT NULL;

-- 我司出运的收料单，未关联出运的设置为 PENDING
UPDATE material_batch mb
LEFT JOIN material_receipt mr ON mb.material_receipt_id = mr.id
SET mb.shipment_status = 'PENDING'
WHERE mb.material_shipment_id IS NULL
AND mr.is_own_transport = TRUE;