-- Material 品号字段重命名及新增客户品号
-- 执行前请备份。适用于 MySQL。

-- 重命名：供应商品号
ALTER TABLE com_material CHANGE COLUMN supplier_material_no supplier_article VARCHAR(100);

-- 重命名：我司品号
ALTER TABLE com_material CHANGE COLUMN internal_material_no internal_article VARCHAR(100);

-- 新增：客户品号
ALTER TABLE com_material ADD COLUMN customer_article VARCHAR(100) NULL AFTER internal_article;
