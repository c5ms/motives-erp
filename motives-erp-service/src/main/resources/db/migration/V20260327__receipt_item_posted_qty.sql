-- 收料单明细：入账数量（记账数量中已走货并分摊到成本的数量）
ALTER TABLE material_purchase_receipt_item
    ADD COLUMN posted_qty DECIMAL(18, 8) NOT NULL DEFAULT 0;
