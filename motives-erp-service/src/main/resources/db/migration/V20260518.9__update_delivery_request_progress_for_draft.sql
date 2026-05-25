-- 更新草稿状态委托的 shipment_progress 为 NA
UPDATE delivery_request
SET shipment_progress = 'NA'
WHERE shipment_progress = 'PENDING' AND status = 'DRAFT';

-- 更新草稿状态委托的 customs_progress 为 NA
UPDATE delivery_request
SET customs_progress = 'NA'
WHERE customs_progress = 'PENDING' AND status = 'DRAFT';

-- 清理 customs_type = 'NA' 的数据
UPDATE delivery_request
SET customs_type = NULL
WHERE customs_type = 'NA';