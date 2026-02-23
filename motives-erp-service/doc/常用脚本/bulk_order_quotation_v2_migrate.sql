-- 大货订单报价关联从 BulkQuotation/BulkQuotationItem 改为 BulkQuotationV2
ALTER TABLE bulk_order ADD COLUMN IF NOT EXISTS quotation_v2_id BIGINT;
ALTER TABLE bulk_order DROP COLUMN IF EXISTS quotation_id;
ALTER TABLE bulk_order DROP COLUMN IF EXISTS quotation_item_id;
