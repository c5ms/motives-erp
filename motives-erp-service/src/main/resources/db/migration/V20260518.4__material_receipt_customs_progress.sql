-- MaterialReceipt: 新增 customs_progress 列
-- 用于跟踪收料单整体的报关进度

-- 1. 添加列
ALTER TABLE material_receipt ADD COLUMN IF NOT EXISTS customs_progress VARCHAR(20) DEFAULT 'NA';

-- 2. 存量数据迁移: 先根据报关责任方设置基础值
-- 规则：报关责任方不是我司 → NA
UPDATE material_receipt
SET customs_progress = 'NA'
WHERE customs_responsibility != 'OUR_COMPANY';

-- 规则：报关责任方是我司 → PENDING（待报关）
UPDATE material_receipt
SET customs_progress = 'PENDING'
WHERE customs_responsibility = 'OUR_COMPANY';

-- 3. 已关联关务受理的数据根据批次状态汇总更新
-- 规则：所有批次已完成 → COMPLETED
UPDATE material_receipt mr
SET customs_progress = 'COMPLETED'
WHERE mr.customs_responsibility = 'OUR_COMPANY'
  AND NOT EXISTS (
    SELECT 1 FROM material_batch mb
    WHERE mb.material_receipt_id = mr.id
      AND mb.customs_progress != 'COMPLETED'
  )
  AND EXISTS (
    SELECT 1 FROM material_batch mb
    WHERE mb.material_receipt_id = mr.id
  );

-- 规则：有批次正在进行 → ONGOING
UPDATE material_receipt mr
SET customs_progress = 'ONGOING'
WHERE mr.customs_responsibility = 'OUR_COMPANY'
  AND EXISTS (
    SELECT 1 FROM material_batch mb
    WHERE mb.material_receipt_id = mr.id
      AND mb.customs_progress = 'ONGOING'
  );

-- 规则：有批次已完成且有批次待报关 → ONGOING（混合状态）
UPDATE material_receipt mr
SET customs_progress = 'ONGOING'
WHERE mr.customs_responsibility = 'OUR_COMPANY'
  AND EXISTS (
    SELECT 1 FROM material_batch mb
    WHERE mb.material_receipt_id = mr.id
      AND mb.customs_progress = 'COMPLETED'
  )
  AND EXISTS (
    SELECT 1 FROM material_batch mb
    WHERE mb.material_receipt_id = mr.id
      AND mb.customs_progress = 'PENDING'
  );