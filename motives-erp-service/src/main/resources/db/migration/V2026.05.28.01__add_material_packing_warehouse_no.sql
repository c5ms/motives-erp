-- 添加物料装箱进仓编号字段
ALTER TABLE material_packing ADD COLUMN warehouse_no VARCHAR(50);

-- 添加注释
COMMENT ON COLUMN material_packing.warehouse_no IS '进仓编号';