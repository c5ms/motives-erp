ALTER TABLE export_order ADD COLUMN IF NOT EXISTS customs_file_id BIGINT;
ALTER TABLE export_order ADD COLUMN IF NOT EXISTS customs_generated_at DATE;
COMMENT ON COLUMN export_order.customs_file_id IS '报关单文件ID';
COMMENT ON COLUMN export_order.customs_generated_at IS '报关单生成时间';
