-- 调拨单不再关联款式
ALTER TABLE stock_transfer_order DROP COLUMN style_id;
