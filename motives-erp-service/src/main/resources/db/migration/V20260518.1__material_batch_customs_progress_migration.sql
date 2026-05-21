-- MaterialBatch: 根据 DeliveryRequest.customsProgress 初始化 customs_progress 历史数据
-- 规则：已关联关务受理的数据设置对应的进度值，未关联的设置为 NA

-- 1. 设置已关联关务受理且报关进行中的批次
UPDATE material_batch mb
SET customs_progress = 'ONGOING'
WHERE mb.material_shipment_id IS NOT NULL
  AND EXISTS (
    SELECT 1 FROM material_shipment ms
    JOIN delivery_request dr ON ms.delivery_request_id = dr.id
    WHERE ms.id = mb.material_shipment_id
      AND dr.customs_acceptance_id IS NOT NULL
      AND dr.customs_progress = 'ONGOING'
  );

-- 2. 设置已关联关务受理且报关完成的批次
UPDATE material_batch mb
SET customs_progress = 'COMPLETED'
WHERE mb.material_shipment_id IS NOT NULL
  AND EXISTS (
    SELECT 1 FROM material_shipment ms
    JOIN delivery_request dr ON ms.delivery_request_id = dr.id
    WHERE ms.id = mb.material_shipment_id
      AND dr.customs_acceptance_id IS NOT NULL
      AND dr.customs_progress = 'COMPLETED'
  );

-- 3. 设置已关联出运委托但未关联关务受理的批次（待报关）
UPDATE material_batch mb
SET customs_progress = 'PENDING'
WHERE mb.material_shipment_id IS NOT NULL
  AND EXISTS (
    SELECT 1 FROM material_shipment ms
    JOIN delivery_request dr ON ms.delivery_request_id = dr.id
    WHERE ms.id = mb.material_shipment_id
      AND dr.customs_acceptance_id IS NULL
      AND dr.customs_progress = 'PENDING'
  );

-- 4. 其余批次保持 NA（默认值，无需更新）
