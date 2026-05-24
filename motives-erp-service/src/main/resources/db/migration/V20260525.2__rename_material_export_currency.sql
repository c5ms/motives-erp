-- 重命名 material_export.currency 为 purchase_currency
ALTER TABLE material_export RENAME COLUMN currency TO purchase_currency;
