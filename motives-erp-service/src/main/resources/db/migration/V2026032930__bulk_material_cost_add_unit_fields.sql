ALTER TABLE bulk_material_cost ADD COLUMN ledger_qty DECIMAL(18, 8) DEFAULT 0 COMMENT '台账数量（采购单位）';
ALTER TABLE bulk_material_cost ADD COLUMN conversion_rate DECIMAL(18, 8) DEFAULT 1 COMMENT '转换比率';
ALTER TABLE bulk_material_cost ADD COLUMN purchase_unit VARCHAR(50) COMMENT '采购单位';
ALTER TABLE bulk_material_cost ADD COLUMN base_unit VARCHAR(50) COMMENT '使用单位';

UPDATE bulk_material_cost mc
JOIN material_purchase_receipt_item ri ON mc.receipt_item_id = ri.id
JOIN sys_material m ON ri.material_id = m.id
SET 
    mc.ledger_qty = mc.consume_qty,
    mc.conversion_rate = COALESCE(m.conversion_rate, 1),
    mc.purchase_unit = m.purchase_unit,
    mc.base_unit = m.base_unit
WHERE mc.ledger_qty IS NULL OR mc.ledger_qty = 0;