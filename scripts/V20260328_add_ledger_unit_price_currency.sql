-- 物料台账添加结算单价、开票单价、币种、合同字段
-- 执行时间：2026-03-28
-- 说明：为 MaterialLedger 添加新字段，支持财务核对和币种显示

-- 1. 添加结算单价（不含费用）
ALTER TABLE material_ledger 
  ADD COLUMN settled_unit_price DECIMAL(18, 4) COMMENT '结算单价（不含费用）';

-- 2. 重命名单价字段为开票单价（含费用）
ALTER TABLE material_ledger 
  CHANGE COLUMN unit_price invoice_unit_price DECIMAL(18, 4) COMMENT '开票单价（含费用）';

-- 3. 添加币种字段（从合同继承）
ALTER TABLE material_ledger 
  ADD COLUMN currency VARCHAR(20) COMMENT '币种（从合同继承）';

-- 4. 添加合同ID字段
ALTER TABLE material_ledger 
  ADD COLUMN contract_id BIGINT COMMENT '合同ID';

-- 5. 更新历史数据：从合同同步币种和合同ID
UPDATE material_ledger ml
  INNER JOIN material_purchase_receipt_item mri ON ml.receipt_item_id = mri.id
  INNER JOIN material_purchase_receipt mr ON mri.receipt_id = mr.id
  INNER JOIN material_purchase_contract mpc ON mr.contract_id = mpc.id
SET 
  ml.currency = mpc.currency,
  ml.contract_id = mpc.id
WHERE ml.currency IS NULL;

-- 6. 更新历史数据：同步结算单价和开票单价
UPDATE material_ledger ml
  INNER JOIN material_purchase_receipt_item mri ON ml.receipt_item_id = mri.id
SET 
  ml.settled_unit_price = mri.settled_unit_price,
  ml.invoice_unit_price = mri.invoice_unit_price;