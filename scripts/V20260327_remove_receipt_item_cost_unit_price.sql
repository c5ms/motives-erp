-- 移除收料条目成本单价字段（以开票单价为唯一口径）
ALTER TABLE material_purchase_receipt_item
DROP COLUMN IF EXISTS cost_unit_price;
