-- 删除 Stock#empty 属性对应列，出清状态由 status 表示
ALTER TABLE stock_v2 DROP COLUMN IF EXISTS is_empty;
