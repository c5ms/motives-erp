-- 重命名 customs_progress 列为 export_progress

-- 1. 重命名 export_order 表的列
ALTER TABLE export_order CHANGE COLUMN customs_progress export_progress VARCHAR(20);

-- 2. 重命名 material_batch 表的列
ALTER TABLE material_batch CHANGE COLUMN customs_progress export_progress VARCHAR(20);
