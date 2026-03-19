-- 收料单明细：记账数量（用于与供应商结算）
ALTER TABLE material_purchase_receipt_item
    ADD COLUMN book_qty DECIMAL(18, 8) NOT NULL DEFAULT 0;

-- 采购计划：已记账数量（根据收料单汇总）
ALTER TABLE material_purchase_schedule
    ADD COLUMN booked_qty DECIMAL(18, 8) NOT NULL DEFAULT 0;
