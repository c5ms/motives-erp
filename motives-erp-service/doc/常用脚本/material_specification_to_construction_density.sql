-- Material：删除 specification，新增 construction（纱织）、density（密度）
-- 执行前请备份。适用于 MySQL。

-- 删除：规格说明
ALTER TABLE com_material DROP COLUMN specification;

-- 新增：纱织
ALTER TABLE com_material ADD COLUMN construction VARCHAR(100) NULL AFTER customs_name;

-- 新增：密度
ALTER TABLE com_material ADD COLUMN density VARCHAR(100) NULL AFTER construction;
