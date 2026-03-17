-- 将 BulkMaterial 表中的 order_consumption 字段重命名为 purchase_consumption
ALTER TABLE bulk_bom_material CHANGE COLUMN `order_consumption` `purchase_consumption` DECIMAL(18,8) COMMENT '采购单耗';
