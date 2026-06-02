-- 添加订舱单ID字段到物料出运表，用于继承出货单的订舱单关联
ALTER TABLE material_export ADD COLUMN booking_id BIGINT NULL;

-- 添加注释
COMMENT ON COLUMN material_export.booking_id IS '订舱单ID，从出货单继承';