-- 库存交易关联库存 v2 调拨单
ALTER TABLE stock_transaction ADD COLUMN stock_transfer_order_id BIGINT NULL;
