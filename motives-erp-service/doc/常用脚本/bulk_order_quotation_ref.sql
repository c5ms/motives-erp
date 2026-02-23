-- 大货订单报价信息改为引用 BulkQuotationItem，删除冗余列
ALTER TABLE bulk_order DROP COLUMN IF EXISTS quotation_cost;
ALTER TABLE bulk_order DROP COLUMN IF EXISTS quotation_price;
ALTER TABLE bulk_order DROP COLUMN IF EXISTS quotation_gp;
