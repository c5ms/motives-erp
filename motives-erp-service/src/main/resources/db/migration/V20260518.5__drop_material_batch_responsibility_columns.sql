-- 删除 material_batch 表的责任方字段，责任方信息统一从 material_receipt 获取
ALTER TABLE material_batch DROP COLUMN shipment_responsibility;
ALTER TABLE material_batch DROP COLUMN  customs_responsibility;
