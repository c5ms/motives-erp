-- Supplier: is_oversea → region
ALTER TABLE sys_supplier ADD COLUMN region VARCHAR(20) DEFAULT 'DOMESTIC';
UPDATE sys_supplier SET region = CASE WHEN is_oversea = true THEN 'OVERSEAS' ELSE 'DOMESTIC' END;
ALTER TABLE sys_supplier DROP COLUMN is_oversea;