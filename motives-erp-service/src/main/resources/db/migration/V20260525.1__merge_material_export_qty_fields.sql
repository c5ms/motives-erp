-- 将 material_export.expected_qty 数据迁移到 ship_quantity
UPDATE material_export SET ship_quantity = expected_qty WHERE expected_qty IS NOT NULL AND ship_quantity IS NULL;

-- 删除 expected_qty 列
ALTER TABLE material_export DROP COLUMN expected_qty;
