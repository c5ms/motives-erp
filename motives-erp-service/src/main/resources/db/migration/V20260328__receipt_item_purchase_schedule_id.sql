-- 收料单明细：purchase_id 更名为 purchase_schedule_id
ALTER TABLE material_purchase_receipt_item RENAME COLUMN purchase_id TO purchase_schedule_id;
