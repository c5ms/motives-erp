-- Company: is_overseas → region
ALTER TABLE sys_company ADD COLUMN region VARCHAR(20) DEFAULT 'DOMESTIC';
UPDATE sys_company SET region = CASE WHEN is_overseas = true THEN 'OVERSEAS' ELSE 'DOMESTIC' END;
-- 不删除is_overseas列（保留观察）